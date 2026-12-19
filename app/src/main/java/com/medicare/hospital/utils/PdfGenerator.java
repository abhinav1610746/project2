package com.medicare.hospital.utils;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.medicare.hospital.models.Bill;
import com.medicare.hospital.models.LabReport;
import com.medicare.hospital.models.Prescription;
import com.medicare.hospital.models.PrescriptionItem;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public final class PdfGenerator {
    private static final int PAGE_WIDTH = 595; // A4 width in pt
    private static final int PAGE_HEIGHT = 842; // A4 height in pt
    private static final int PRIMARY = 0xFF2563EB;
    private static final int TEAL = 0xFF14B8A6;
    private static final int NAVY = 0xFF0F172A;
    private static final int MUTED = 0xFF64748B;
    private static final int LIGHT_BG = 0xFFF1F5F9;

    private PdfGenerator() {}

    public static File generatePrescriptionPdf(Context context, Prescription rx) throws IOException {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create());
        Canvas c = page.getCanvas();
        int y = drawHeader(c, "DIGITAL PRESCRIPTION", "Rx ID: " + rx.getPrescriptionId());

        // Doctor & Patient Box
        Paint boxPaint = paint(LIGHT_BG);
        c.drawRoundRect(new RectF(36, y, PAGE_WIDTH - 36, y + 92), 10, 10, boxPaint);

        c.drawText("PRESCRIBING DOCTOR", 52, y + 22, textPaint(MUTED, 9, true));
        c.drawText(safe(rx.getDoctorName()), 52, y + 40, textPaint(NAVY, 13, true));
        c.drawText(safe(rx.getDoctorSpecialization()), 52, y + 58, textPaint(MUTED, 11, false));
        c.drawText("Date: " + DateUtils.formatIsoToDisplay(rx.getCreatedDate()), 52, y + 76, textPaint(MUTED, 10, false));

        c.drawText("PATIENT DETAILS", 320, y + 22, textPaint(MUTED, 9, true));
        c.drawText(safe(rx.getPatientName()), 320, y + 40, textPaint(NAVY, 13, true));
        c.drawText(safe(rx.getPatientAgeGender()), 320, y + 58, textPaint(MUTED, 11, false));
        c.drawText("Patient ID: " + safe(rx.getPatientId()), 320, y + 76, textPaint(MUTED, 10, false));
        y += 116;

        // Diagnosis
        c.drawText("DIAGNOSIS", 36, y, textPaint(PRIMARY, 10, true));
        y += 18;
        c.drawText(safe(rx.getDiagnosis()), 36, y, textPaint(NAVY, 13, true));
        y += 30;

        // Medicines Table Header
        c.drawRoundRect(new RectF(36, y, PAGE_WIDTH - 36, y + 28), 6, 6, paint(PRIMARY));
        c.drawText("Medicine", 48, y + 18, textPaint(Color.WHITE, 11, true));
        c.drawText("Dosage", 250, y + 18, textPaint(Color.WHITE, 11, true));
        c.drawText("Frequency", 350, y + 18, textPaint(Color.WHITE, 11, true));
        c.drawText("Duration", 470, y + 18, textPaint(Color.WHITE, 11, true));
        y += 34;

        Paint linePaint = paint(0xFFE2E8F0);
        linePaint.setStrokeWidth(1f);
        for (PrescriptionItem item : rx.getMedicines()) {
            c.drawText(truncate(item.getMedicineName(), 28), 48, y + 16, textPaint(NAVY, 11, true));
            c.drawText(safe(item.getDosage()), 250, y + 16, textPaint(NAVY, 11, false));
            c.drawText(safe(item.getFrequency()), 350, y + 16, textPaint(NAVY, 11, false));
            c.drawText(safe(item.getDuration()), 470, y + 16, textPaint(NAVY, 11, false));
            y += 28;
            c.drawLine(36, y, PAGE_WIDTH - 36, y, linePaint);
        }

        y += 26;
        c.drawText("ADDITIONAL INSTRUCTIONS", 36, y, textPaint(PRIMARY, 10, true));
        y += 18;
        y = drawWrappedText(c, safe(rx.getInstructions()), 36, y, PAGE_WIDTH - 72, 16, textPaint(NAVY, 11, false));

        y += 20;
        c.drawRoundRect(new RectF(36, y, PAGE_WIDTH - 36, y + 40), 8, 8, paint(0xFFF0FDFA));
        c.drawText("Follow-Up Date:  " + DateUtils.formatIsoToDisplay(rx.getFollowUpDate()), 52, y + 25, textPaint(0xFF0F766E, 12, true));

        drawFooter(c, "Electronically signed by " + safe(rx.getDoctorName()) + " • Valid hospital prescription (Demo Data)");
        doc.finishPage(page);
        return savePdf(context, doc, "Prescription_" + rx.getPrescriptionId() + ".pdf");
    }

    public static File generateInvoicePdf(Context context, Bill bill) throws IOException {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create());
        Canvas c = page.getCanvas();
        int y = drawHeader(c, "HOSPITAL INVOICE", "Invoice #: " + bill.getInvoiceNumber());

        c.drawRoundRect(new RectF(36, y, PAGE_WIDTH - 36, y + 76), 10, 10, paint(LIGHT_BG));
        c.drawText("BILLED TO", 52, y + 22, textPaint(MUTED, 9, true));
        c.drawText(safe(bill.getPatientName()), 52, y + 42, textPaint(NAVY, 14, true));
        c.drawText("Patient ID: " + safe(bill.getPatientId()), 52, y + 60, textPaint(MUTED, 10, false));

        String status = bill.getPaymentStatus() == null ? "PENDING" : bill.getPaymentStatus().toUpperCase();
        int badgeColor = "PAID".equals(status) ? 0xFF16A34A : 0xFFD97706;
        c.drawRoundRect(new RectF(420, y + 18, 540, y + 44), 13, 13, paint(badgeColor));
        Paint stPaint = textPaint(Color.WHITE, 11, true);
        stPaint.setTextAlign(Paint.Align.CENTER);
        c.drawText(status, 480, y + 35, stPaint);
        c.drawText("Date: " + DateUtils.formatIsoToDisplay(bill.getBillDate()), 420, y + 62, textPaint(MUTED, 10, false));
        y += 102;

        // Charges Table
        c.drawRoundRect(new RectF(36, y, PAGE_WIDTH - 36, y + 30), 6, 6, paint(PRIMARY));
        c.drawText("Description", 48, y + 19, textPaint(Color.WHITE, 11, true));
        Paint amtHdr = textPaint(Color.WHITE, 11, true);
        amtHdr.setTextAlign(Paint.Align.RIGHT);
        c.drawText("Amount (INR)", PAGE_WIDTH - 48, y + 19, amtHdr);
        y += 38;

        y = drawInvoiceRow(c, "Consultation Charges", bill.getConsultationCharges(), y);
        y = drawInvoiceRow(c, "Medicine & Pharmacy Charges", bill.getMedicineCharges(), y);
        y = drawInvoiceRow(c, "Laboratory & Diagnostic Charges", bill.getLaboratoryCharges(), y);
        y = drawInvoiceRow(c, "Room & Ward Charges", bill.getRoomCharges(), y);
        y = drawInvoiceRow(c, "Treatment & Procedure Charges", bill.getTreatmentCharges(), y);

        y += 14;
        c.drawRoundRect(new RectF(36, y, PAGE_WIDTH - 36, y + 48), 8, 8, paint(0xFFEFF6FF));
        c.drawText("TOTAL PAYABLE AMOUNT", 52, y + 30, textPaint(PRIMARY, 13, true));
        Paint totalVal = textPaint(PRIMARY, 18, true);
        totalVal.setTextAlign(Paint.Align.RIGHT);
        c.drawText(DateUtils.formatCurrencyExact(bill.getTotalAmount()), PAGE_WIDTH - 52, y + 31, totalVal);
        y += 72;

        if (bill.getPaymentMethod() != null && !bill.getPaymentMethod().isEmpty()) {
            String methodLabel = Constants.METHOD_SIMULATED_ONLINE.equals(bill.getPaymentMethod())
                    ? "Simulated Online Payment (Demo Only)" : "Cash Payment";
            c.drawText("Payment Method: " + methodLabel, 36, y, textPaint(NAVY, 11, false));
            y += 20;
        }
        if (bill.getNotes() != null && !bill.getNotes().isEmpty()) {
            c.drawText("Notes: " + bill.getNotes(), 36, y, textPaint(MUTED, 10, false));
        }

        drawFooter(c, "Computer-generated invoice • MediCare Smart Hospital Management System (Academic Demo)");
        doc.finishPage(page);
        return savePdf(context, doc, "Invoice_" + bill.getInvoiceNumber() + ".pdf");
    }

    public static File generateLabReportPdf(Context context, LabReport report) throws IOException {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create());
        Canvas c = page.getCanvas();
        int y = drawHeader(c, "LABORATORY REPORT", "Report ID: " + report.getReportId());

        c.drawRoundRect(new RectF(36, y, PAGE_WIDTH - 36, y + 80), 10, 10, paint(LIGHT_BG));
        c.drawText("Patient: " + safe(report.getPatientName()), 52, y + 26, textPaint(NAVY, 12, true));
        c.drawText("Referred By: " + safe(report.getDoctorName()), 52, y + 48, textPaint(MUTED, 11, false));
        c.drawText("Date: " + DateUtils.formatIsoToDisplay(report.getReportDate()), 52, y + 66, textPaint(MUTED, 10, false));
        c.drawText("Status: " + safe(report.getStatus()).toUpperCase(), 380, y + 26, textPaint(TEAL, 11, true));
        y += 108;

        c.drawText("TEST PERFORMED", 36, y, textPaint(PRIMARY, 10, true));
        y += 20;
        c.drawText(safe(report.getTestName()), 36, y, textPaint(NAVY, 16, true));
        y += 32;

        c.drawText("RESULT SUMMARY", 36, y, textPaint(PRIMARY, 10, true));
        y += 20;
        y = drawWrappedText(c, safe(report.getResultSummary()), 36, y, PAGE_WIDTH - 72, 18, textPaint(NAVY, 12, false));
        y += 24;

        c.drawText("REFERENCE RANGE", 36, y, textPaint(PRIMARY, 10, true));
        y += 20;
        c.drawText(safe(report.getReferenceRange()), 36, y, textPaint(MUTED, 11, false));

        drawFooter(c, "MediCare Diagnostic Laboratory • Fictional demonstration report");
        doc.finishPage(page);
        return savePdf(context, doc, "LabReport_" + report.getReportId() + ".pdf");
    }

    public static void openOrSharePdf(Context context, File file) {
        try {
            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            Intent chooser = Intent.createChooser(intent, "Open PDF Document");
            context.startActivity(chooser);
        } catch (Exception e) {
            Toast.makeText(context, "Saved PDF: " + file.getName(), Toast.LENGTH_LONG).show();
        }
    }

    private static int drawHeader(Canvas c, String docTitle, String refId) {
        c.drawRect(0, 0, PAGE_WIDTH, 96, paint(PRIMARY));
        c.drawRect(0, 92, PAGE_WIDTH, 98, paint(TEAL));
        c.drawText("MediCare Hospital", 36, 40, textPaint(Color.WHITE, 20, true));
        c.drawText("42 Healthcare Avenue, Sector 18, New Delhi • +91-11-4000-1080", 36, 62, textPaint(0xFFDBEAFE, 10, false));
        c.drawText(refId, 36, 80, textPaint(Color.WHITE, 10, false));

        Paint rightTitle = textPaint(Color.WHITE, 13, true);
        rightTitle.setTextAlign(Paint.Align.RIGHT);
        c.drawText(docTitle, PAGE_WIDTH - 36, 46, rightTitle);
        return 122;
    }

    private static int drawInvoiceRow(Canvas c, String label, double amount, int y) {
        c.drawText(label, 48, y + 16, textPaint(NAVY, 11, false));
        Paint right = textPaint(NAVY, 11, true);
        right.setTextAlign(Paint.Align.RIGHT);
        c.drawText(DateUtils.formatCurrencyExact(amount), PAGE_WIDTH - 48, y + 16, right);
        Paint line = paint(0xFFE2E8F0);
        line.setStrokeWidth(1f);
        c.drawLine(36, y + 28, PAGE_WIDTH - 36, y + 28, line);
        return y + 32;
    }

    private static void drawFooter(Canvas c, String text) {
        Paint line = paint(0xFFE2E8F0);
        c.drawLine(36, PAGE_HEIGHT - 56, PAGE_WIDTH - 36, PAGE_HEIGHT - 56, line);
        Paint p = textPaint(MUTED, 9, false);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText(text, PAGE_WIDTH / 2f, PAGE_HEIGHT - 36, p);
    }

    private static int drawWrappedText(Canvas c, String text, int x, int y, int maxWidth, int lineHeight, Paint p) {
        if (text.isEmpty()) return y + lineHeight;
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String w : words) {
            String candidate = line.length() == 0 ? w : line + " " + w;
            if (p.measureText(candidate) > maxWidth && line.length() > 0) {
                c.drawText(line.toString(), x, y, p);
                y += lineHeight;
                line = new StringBuilder(w);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) {
            c.drawText(line.toString(), x, y, p);
            y += lineHeight;
        }
        return y;
    }

    private static File savePdf(Context context, PdfDocument doc, String filename) throws IOException {
        File dir = new File(context.getCacheDir(), "pdfs");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, filename.replaceAll("[^a-zA-Z0-9._-]", "_"));
        try (FileOutputStream fos = new FileOutputStream(file)) {
            doc.writeTo(fos);
        } finally {
            doc.close();
        }
        return file;
    }

    private static Paint paint(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        return p;
    }

    private static Paint textPaint(int color, float size, boolean bold) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(size);
        p.setTypeface(Typeface.create(Typeface.SANS_SERIF, bold ? Typeface.BOLD : Typeface.NORMAL));
        return p;
    }

    private static String safe(String s) {
        return s == null || s.isEmpty() ? "-" : s;
    }

    private static String truncate(String s, int max) {
        String val = safe(s);
        return val.length() <= max ? val : val.substring(0, max - 1) + "…";
    }
}
