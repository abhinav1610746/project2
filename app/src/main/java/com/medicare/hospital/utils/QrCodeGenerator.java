package com.medicare.hospital.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import java.nio.charset.StandardCharsets;

/**
 * Pure-Java ISO/IEC 18004 QR Code generator (Versions 1-4, Byte mode, EC Level L).
 * Generates genuinely scannable QR codes offline without external dependencies.
 */
public final class QrCodeGenerator {
    // Data codewords and EC codewords for Versions 1..4 at EC Level L
    private static final int[] DATA_CODEWORDS = {0, 19, 34, 55, 80};
    private static final int[] EC_CODEWORDS = {0, 7, 10, 15, 20};
    private static final int[] ALIGN_POS = {0, -1, 18, 22, 26};
    // Format info for EC Level L (01) + Mask 0 (000) -> BCH(15,5) ^ 0x5412
    private static final int FORMAT_INFO_L_M0 = 0x77C4;

    private static final int[] EXP = new int[512];
    private static final int[] LOG = new int[256];

    static {
        int x = 1;
        for (int i = 0; i < 255; i++) {
            EXP[i] = x;
            LOG[x] = i;
            x <<= 1;
            if ((x & 0x100) != 0) x ^= 0x11D;
        }
        for (int i = 255; i < 512; i++) EXP[i] = EXP[i - 255];
    }

    private QrCodeGenerator() {}

    public static Bitmap generateQrBitmap(String content, int sizePx) {
        if (content == null) content = "";
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > 78) {
            byte[] trimmed = new byte[78];
            System.arraycopy(bytes, 0, trimmed, 0, 78);
            bytes = trimmed;
        }

        int version = chooseVersion(bytes.length);
        int size = 17 + version * 4;
        byte[] data = encodeData(bytes, version);
        byte[] ec = computeReedSolomon(data, EC_CODEWORDS[version]);
        byte[] all = new byte[data.length + ec.length];
        System.arraycopy(data, 0, all, 0, data.length);
        System.arraycopy(ec, 0, all, data.length, ec.length);

        boolean[][] modules = new boolean[size][size];
        boolean[][] isFunction = new boolean[size][size];

        // Finder patterns & separators
        placeFinder(modules, isFunction, 0, 0);
        placeFinder(modules, isFunction, size - 7, 0);
        placeFinder(modules, isFunction, 0, size - 7);

        // Timing patterns
        for (int i = 8; i < size - 8; i++) {
            boolean dark = (i % 2 == 0);
            setFunc(modules, isFunction, i, 6, dark);
            setFunc(modules, isFunction, 6, i, dark);
        }

        // Alignment pattern (versions >= 2)
        if (version >= 2) {
            int pos = ALIGN_POS[version];
            placeAlignment(modules, isFunction, pos, pos);
        }

        // Dark module
        setFunc(modules, isFunction, 8, size - 8, true);

        // Reserve format info areas
        for (int i = 0; i <= 8; i++) {
            if (i != 6) {
                isFunction[8][i] = true;
                isFunction[i][8] = true;
            }
        }
        for (int i = 0; i < 8; i++) {
            isFunction[8][size - 1 - i] = true;
        }
        for (int i = 0; i < 7; i++) {
            isFunction[size - 1 - i][8] = true;
        }

        // Place data bits in zig-zag order
        int bitIdx = 0;
        int totalBits = all.length * 8;
        boolean up = true;
        for (int right = size - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int v = 0; v < size; v++) {
                int y = up ? (size - 1 - v) : v;
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    if (!isFunction[y][x]) {
                        boolean dark = false;
                        if (bitIdx < totalBits) {
                            dark = ((all[bitIdx >>> 3] >>> (7 - (bitIdx & 7))) & 1) != 0;
                            bitIdx++;
                        }
                        // Mask pattern 0: (x + y) % 2 == 0
                        if ((x + y) % 2 == 0) dark = !dark;
                        modules[y][x] = dark;
                    }
                }
            }
            up = !up;
        }

        // Draw format info bits (EC L, Mask 0)
        placeFormatInfo(modules, size);

        // Render with 4-module quiet zone
        int quiet = 4;
        int totalModules = size + quiet * 2;
        int scale = Math.max(1, sizePx / totalModules);
        int imgSize = totalModules * scale;
        Bitmap bmp = Bitmap.createBitmap(imgSize, imgSize, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(Color.WHITE);

        int[] pixels = new int[imgSize * imgSize];
        for (int i = 0; i < pixels.length; i++) pixels[i] = Color.WHITE;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (modules[y][x]) {
                    int startX = (x + quiet) * scale;
                    int startY = (y + quiet) * scale;
                    for (int dy = 0; dy < scale; dy++) {
                        int rowOffset = (startY + dy) * imgSize;
                        for (int dx = 0; dx < scale; dx++) {
                            pixels[rowOffset + startX + dx] = 0xFF0F172A; // crisp Dark Navy
                        }
                    }
                }
            }
        }
        bmp.setPixels(pixels, 0, imgSize, 0, 0, imgSize, imgSize);
        return Bitmap.createScaledBitmap(bmp, sizePx, sizePx, false);
    }

    private static int chooseVersion(int len) {
        if (len <= 17) return 1;
        if (len <= 32) return 2;
        if (len <= 53) return 3;
        return 4;
    }

    private static byte[] encodeData(byte[] input, int version) {
        int dataCodewords = DATA_CODEWORDS[version];
        int totalBits = dataCodewords * 8;
        int[] bits = new int[totalBits];
        int pos = 0;

        // Mode indicator: Byte = 0100
        pos = appendBits(bits, pos, 0b0100, 4);
        // Character count (8 bits for versions 1-9)
        pos = appendBits(bits, pos, input.length, 8);
        // Payload bytes
        for (byte b : input) {
            pos = appendBits(bits, pos, b & 0xFF, 8);
        }
        // Terminator (up to 4 zeros)
        int term = Math.min(4, totalBits - pos);
        pos += term;
        // Pad to byte boundary
        while (pos % 8 != 0) pos++;

        byte[] result = new byte[dataCodewords];
        for (int i = 0; i < pos / 8; i++) {
            int val = 0;
            for (int b = 0; b < 8; b++) val = (val << 1) | bits[i * 8 + b];
            result[i] = (byte) val;
        }
        // Pad codewords 0xEC, 0x11 alternating
        boolean toggle = true;
        for (int i = pos / 8; i < dataCodewords; i++) {
            result[i] = (byte) (toggle ? 0xEC : 0x11);
            toggle = !toggle;
        }
        return result;
    }

    private static int appendBits(int[] bits, int pos, int val, int count) {
        for (int i = count - 1; i >= 0; i--) {
            if (pos < bits.length) bits[pos++] = (val >>> i) & 1;
        }
        return pos;
    }

    private static byte[] computeReedSolomon(byte[] data, int ecLen) {
        int[] gen = generatorPoly(ecLen);
        int[] rem = new int[ecLen];
        for (byte b : data) {
            int factor = (b & 0xFF) ^ rem[0];
            System.arraycopy(rem, 1, rem, 0, ecLen - 1);
            rem[ecLen - 1] = 0;
            if (factor != 0) {
                for (int i = 0; i < ecLen; i++) {
                    rem[i] ^= gfMul(gen[i], factor);
                }
            }
        }
        byte[] out = new byte[ecLen];
        for (int i = 0; i < ecLen; i++) out[i] = (byte) rem[i];
        return out;
    }

    private static int[] generatorPoly(int degree) {
        int[] poly = new int[degree];
        poly[degree - 1] = 1;
        int root = 1;
        for (int i = 0; i < degree; i++) {
            for (int j = 0; j < degree; j++) {
                poly[j] = gfMul(poly[j], root);
                if (j + 1 < degree) poly[j] ^= poly[j + 1];
            }
            root = gfMul(root, 2);
        }
        return poly;
    }

    private static int gfMul(int a, int b) {
        if (a == 0 || b == 0) return 0;
        return EXP[LOG[a] + LOG[b]];
    }

    private static void setFunc(boolean[][] m, boolean[][] f, int x, int y, boolean dark) {
        m[y][x] = dark;
        f[y][x] = true;
    }

    private static void placeFinder(boolean[][] m, boolean[][] f, int ox, int oy) {
        int size = m.length;
        for (int dy = -1; dy <= 7; dy++) {
            for (int dx = -1; dx <= 7; dx++) {
                int x = ox + dx, y = oy + dy;
                if (x < 0 || x >= size || y < 0 || y >= size) continue;
                boolean dark = dx >= 0 && dx <= 6 && dy >= 0 && dy <= 6 &&
                        (dx == 0 || dx == 6 || dy == 0 || dy == 6 || (dx >= 2 && dx <= 4 && dy >= 2 && dy <= 4));
                setFunc(m, f, x, y, dark);
            }
        }
    }

    private static void placeAlignment(boolean[][] m, boolean[][] f, int cx, int cy) {
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                boolean dark = Math.max(Math.abs(dx), Math.abs(dy)) != 1;
                setFunc(m, f, cx + dx, cy + dy, dark);
            }
        }
    }

    private static void placeFormatInfo(boolean[][] m, int size) {
        for (int i = 0; i <= 5; i++) m[8][i] = bit(i);
        m[8][7] = bit(6);
        m[8][8] = bit(7);
        m[7][8] = bit(8);
        for (int i = 9; i < 15; i++) m[14 - i][8] = bit(i);

        for (int i = 0; i < 8; i++) m[8][size - 1 - i] = bit(i);
        for (int i = 8; i < 15; i++) m[size - 15 + i][8] = bit(i);
    }

    private static boolean bit(int index) {
        return ((FORMAT_INFO_L_M0 >>> (14 - index)) & 1) != 0;
    }
}
