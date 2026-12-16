package com.cotizarte.backend.application.port.in.user;

public interface IChangePasswordUseCase {
    void changePassword(Long id, String currentPassword, String newPassword);
}
