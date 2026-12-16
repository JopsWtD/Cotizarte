package com.cotizarte.backend.infrastructure.adapter.in.web.controller;

import com.cotizarte.backend.application.port.in.bakeryadmin.ICreateBakeryAdminUseCase;
import com.cotizarte.backend.application.port.in.bakeryadmin.IRetrieveBakeryAdminUseCase;
import com.cotizarte.backend.application.port.out.CurrentUserPort;
import com.cotizarte.backend.application.response.ApiResponse;
import com.cotizarte.backend.application.response.CotizArtePageResponse;
import com.cotizarte.backend.application.utils.ResponseBuilder;
import com.cotizarte.backend.domain.model.BakeryAdmin;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.request.RegisterUserRequest;
import com.cotizarte.backend.infrastructure.adapter.in.web.dto.response.UserResponse;
import com.cotizarte.backend.infrastructure.adapter.in.web.mapper.UserWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * BakeryAdmin solo contiene la FK hacia users; se reutiliza UserResponse.
 * Sus datos personales se modifican mediante /api/users/me.
 */
@RestController
@RequestMapping("/api/bakery-admins")
@RequiredArgsConstructor
public class BakeryAdminController {

    private final ICreateBakeryAdminUseCase createBakeryAdminUseCase;
    private final IRetrieveBakeryAdminUseCase retrieveBakeryAdminUseCase;
    private final CurrentUserPort currentUserPort;
    private final UserWebMapper userWebMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterUserRequest request) {
        BakeryAdmin admin = createBakeryAdminUseCase.createBakeryAdmin(userWebMapper.toDomain(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(ResponseBuilder.successMessage(
                "Administrador de repostería registrado correctamente.", userWebMapper.toResponse(admin.getUser())));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMe() {
        BakeryAdmin admin = retrieveBakeryAdminUseCase.getBakeryAdminById(currentUserPort.current().id());
        return ResponseEntity.ok(ResponseBuilder.successMessage("Administrador consultado correctamente.",
                userWebMapper.toResponse(admin.getUser())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Administrador consultado correctamente.",
                userWebMapper.toResponse(retrieveBakeryAdminUseCase.getBakeryAdminById(id).getUser())));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CotizArtePageResponse<UserResponse>>> search(
            @PageableDefault(size = 20, sort = "userId") Pageable pageable) {
        return ResponseEntity.ok(ResponseBuilder.successMessage("Administradores consultados correctamente.",
                CotizArtePageResponse.from(retrieveBakeryAdminUseCase.search(pageable),
                        admin -> userWebMapper.toResponse(admin.getUser()))));
    }
}
