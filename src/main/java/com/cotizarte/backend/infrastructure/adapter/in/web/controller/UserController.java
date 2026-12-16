package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.dto.UserSearchCriteria;
import com.cotizarte.backend.application.port.in.user.IActivateUserUseCase;
import com.cotizarte.backend.application.port.in.user.IChangePasswordUseCase;
import com.cotizarte.backend.application.port.in.user.IDeactivateUserUseCase;
import com.cotizarte.backend.application.port.in.user.IRetrieveUserUseCase;
import com.cotizarte.backend.application.port.in.user.IUpdateUserUseCase;
import com.cotizarte.backend.application.port.out.CurrentUserPort;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import com.cotizarte.backend.domain.enums.Role;
import com.cotizarte.backend.domain.exception.CotizArteForbiddenException;
import com.cotizarte.backend.domain.model.Actor;
import com.cotizarte.backend.domain.model.User;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.ChangePasswordRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.UpdateUserRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.UserResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.UserWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final IRetrieveUserUseCase retrieveUserUseCase;
    private final IUpdateUserUseCase updateUserUseCase;
    private final IChangePasswordUseCase changePasswordUseCase;
    private final IActivateUserUseCase activateUserUseCase;
    private final IDeactivateUserUseCase deactivateUserUseCase;
    private final CurrentUserPort currentUserPort;
    private final UserWebMapper userWebMapper;

    // ---------- Cuenta propia (cualquier usuario autenticado)

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMe() {
        User user = retrieveUserUseCase.getUserById(currentUserPort.current().id());
        return ResponseEntity.ok(ResponseBuilder.successMessage("Usuario consultado correctamente.", userWebMapper.toResponse(user)));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateMe(@Valid @RequestBody UpdateUserRequest request) {
        User updated = updateUserUseCase.updateUser(currentUserPort.current().id(), userWebMapper.toDomain(request));
        return ResponseEntity.ok(ResponseBuilder.successMessage("Usuario actualizado correctamente.", userWebMapper.toResponse(updated)));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changeMyPassword(@Valid @RequestBody ChangePasswordRequest request) {
        changePasswordUseCase.changePassword(currentUserPort.current().id(), request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok(ResponseBuilder.successMessage("Contraseña actualizada correctamente."));
    }

    @PatchMapping("/me/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivateMe() {
        deactivateUserUseCase.deactivateUser(currentUserPort.current().id());
        return ResponseEntity.ok(ResponseBuilder.successMessage("Cuenta desactivada correctamente."));
    }

    // ---------- Gestión de usuarios (BAKERY_ADMIN; ver SecurityConfig)

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<UserResponse>>> search(
            @ModelAttribute UserSearchCriteria criteria,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Usuarios consultados correctamente.",
                CotizArtePageResponse.from(retrieveUserUseCase.search(criteria, pageable), userWebMapper::toResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Usuario consultado correctamente.",
                userWebMapper.toResponse(retrieveUserUseCase.getUserById(id))));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Void>> activate(@PathVariable Long id) {
        assertCanManage(id);
        activateUserUseCase.activateUser(id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Usuario activado correctamente."));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable Long id) {
        assertCanManage(id);
        deactivateUserUseCase.deactivateUser(id);
        return ResponseEntity.ok(ResponseBuilder.successMessage("Usuario desactivado correctamente."));
    }

    /**
     * El esquema no tiene rol de administrador de plataforma: un administrador de repostería
     * puede gestionar cuentas de clientes o su propia cuenta, nunca la de otro administrador.
     */
    private void assertCanManage(Long targetUserId) {
        Actor actor = currentUserPort.current();
        User target = retrieveUserUseCase.getUserById(targetUserId);
        if (target.getRole() == Role.BAKERY_ADMIN && !target.getId().equals(actor.id())) {
            throw new CotizArteForbiddenException("No puedes gestionar la cuenta de otro administrador.");
        }
    }
}
