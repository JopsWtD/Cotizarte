package com.cotizarte.backend.application.port.in.user;

import com.cotizarte.backend.application.dto.UserSearchCriteria;
import com.cotizarte.backend.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRetrieveUserUseCase {

    User getUserById(Long id);

    Page<User> search(UserSearchCriteria userSearchCriteria, Pageable pageable);
}
