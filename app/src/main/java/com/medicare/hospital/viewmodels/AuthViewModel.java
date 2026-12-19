package com.medicare.hospital.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.medicare.hospital.models.User;
import com.medicare.hospital.repositories.MediCareRepository;

public class AuthViewModel extends AndroidViewModel {
    private final MediCareRepository repo;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<User> authenticatedUser = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.repo = MediCareRepository.getInstance(application);
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<User> getAuthenticatedUser() { return authenticatedUser; }

    public void login(String email, String password) {
        loading.setValue(true);
        error.setValue(null);
        repo.login(email, password, new MediCareRepository.AuthCallback() {
            @Override public void onSuccess(User user, String linkedId) {
                loading.postValue(false);
                authenticatedUser.postValue(user);
            }
            @Override public void onError(String err) {
                loading.postValue(false);
                error.postValue(err);
            }
        });
    }

    public void registerPatient(String name, String email, String phone, String password,
                                int age, String gender, String bloodGroup) {
        loading.setValue(true);
        error.setValue(null);
        repo.registerPatient(name, email, phone, password, age, gender, bloodGroup, new MediCareRepository.AuthCallback() {
            @Override public void onSuccess(User user, String linkedId) {
                loading.postValue(false);
                authenticatedUser.postValue(user);
            }
            @Override public void onError(String err) {
                loading.postValue(false);
                error.postValue(err);
            }
        });
    }

    public void loginDemoRole(String role) {
        loading.setValue(true);
        repo.loginAsDemoRole(role, new MediCareRepository.AuthCallback() {
            @Override public void onSuccess(User user, String linkedId) {
                loading.postValue(false);
                authenticatedUser.postValue(user);
            }
            @Override public void onError(String err) {
                loading.postValue(false);
                error.postValue(err);
            }
        });
    }
}
