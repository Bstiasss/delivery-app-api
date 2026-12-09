package com.deliveryapp.backend.user.service;

import com.deliveryapp.backend.common.pagination.PaginationQuery;
import com.deliveryapp.backend.common.pagination.PaginationResult;
import com.deliveryapp.backend.product.exception.InvalidParameterSortByException;
import com.deliveryapp.backend.user.dto.UserRequestDTO;
import com.deliveryapp.backend.user.dto.UserResponseDTO;
import com.deliveryapp.backend.user.dto.UserUpdateRequestDTO;
import com.deliveryapp.backend.user.enums.ERole;
import com.deliveryapp.backend.user.exception.UserNotFoundException;
import com.deliveryapp.backend.user.filter.UserFilter;
import com.deliveryapp.backend.user.mapper.UserMapper;
import com.deliveryapp.backend.user.model.User;
import com.deliveryapp.backend.user.repository.UserRepository;
import com.deliveryapp.backend.user.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.deliveryapp.backend.common.email.AdminDeletionEmailNotifier;
import com.deliveryapp.backend.order.enums.EOrderStatus;
import com.deliveryapp.backend.order.repository.OrderRepository;
import com.deliveryapp.backend.user.repository.EmailVerificationTokenRepository;
import com.deliveryapp.backend.user.repository.PasswordResetTokenRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.deliveryapp.backend.common.enums.EApprovalStatus;
import com.deliveryapp.backend.common.email.ApprovalEmailNotifier;
import com.deliveryapp.backend.common.dto.ApprovalDecisionDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class UserService implements IUserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final OrderRepository orderRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final AdminDeletionEmailNotifier deletionEmailNotifier;
    private final ApprovalEmailNotifier approvalEmailNotifier;

    @Transactional(readOnly = true)
    @Override
    public PaginationResult<UserResponseDTO> findAll(
            PaginationQuery paginationQuery,
            UserFilter userFilter) {

        if (!(paginationQuery.getDirection().equalsIgnoreCase("asc")
                || paginationQuery.getDirection().equalsIgnoreCase("desc"))) {

            throw new InvalidParameterSortByException(
                    "Parametro direction solo acepta valores: asc , desc"
            );
        }

        if (!(paginationQuery.getSortBy().equalsIgnoreCase("id")
                || paginationQuery.getSortBy().equalsIgnoreCase("name")
                || paginationQuery.getSortBy().equalsIgnoreCase("lastName")
                || paginationQuery.getSortBy().equalsIgnoreCase("email")
                || paginationQuery.getSortBy().equalsIgnoreCase("role"))) {

            throw new InvalidParameterSortByException(
                    "Parametro sortBy solo acepta valores: id , name, lastName, email, role"
            );
        }

        PageRequest pageRequest = PageRequest.of(
                paginationQuery.getPage(),
                paginationQuery.getSize(),
                Sort.by(
                        Sort.Direction.fromString(
                                paginationQuery.getDirection()
                        ),
                        paginationQuery.getSortBy()
                )
        );

        Specification<User> specification = Specification.allOf(
                UserSpecification.byId(userFilter.getId())
                        .and(UserSpecification.byName(userFilter.getName()))
                        .and(UserSpecification.byLastName(userFilter.getLastName()))
                        .and(UserSpecification.byEmail(userFilter.getEmail()))
                        .and(UserSpecification.byRole(userFilter.getRole()))
                        .and(UserSpecification.byEmailVerified(userFilter.getEmailVerified()))
        );

        Page<User> page = userRepository.findAll(specification, pageRequest);

        return new PaginationResult<>(
                page.getContent()
                        .stream()
                        .map(userMapper::toResponse)
                        .toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages(),
                page.getTotalElements()
        );
    }

    @Override
    public List<UserResponseDTO> findAllByRole(ERole role) {
        return userRepository.findAllByRole(role)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    public Optional<UserResponseDTO> findById(Long id) {
        return userRepository.findById(id).map(userMapper::toResponse);
    }

    @Override
    public UserResponseDTO save(UserRequestDTO dto) {
        User savedUser = userRepository.save(userMapper.toEntity(dto));
        return userMapper.toResponse(savedUser);
    }

    public UserResponseDTO saveMyUserProfile(Long id, UserUpdateRequestDTO dto) {

        User existingUser = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        existingUser.setName(dto.getName());
        existingUser.setLastName(dto.getLastName());
        if (dto.getPassword() != null)
                existingUser.setPassword(dto.getPassword());

        User savedUser = userRepository.save(existingUser);
        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponseDTO update(Long id, UserRequestDTO dto) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        existingUser.setName(dto.getName());
        existingUser.setLastName(dto.getLastName());
        existingUser.setEmail(dto.getEmail());
        existingUser.setPassword(dto.getPassword());
        existingUser.setRole(dto.getRole());

        User updatedUser = userRepository.save(existingUser);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        List<EOrderStatus> terminalStatuses = List.of(
                EOrderStatus.COMPLETED,
                EOrderStatus.CANCELLED
        );

        boolean hasActiveOrders =
                orderRepository.existsByConsumerIdAndStatusNotIn(
                        id,
                        terminalStatuses
                )
                        ||
                        orderRepository.existsByRiderIdAndStatusNotIn(
                                id,
                                terminalStatuses
                        )
                        ||
                        orderRepository.existsByStore_Owner_IdAndStatusNotIn(
                                id,
                                terminalStatuses
                        );

        if (hasActiveOrders) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar esta cuenta porque tiene pedidos que todavía no finalizaron"
            );
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean deletedByAdministrator =
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_ADMINISTRATOR")
                        );

        boolean deletingAnotherUser =
                !authentication.getName().equalsIgnoreCase(existingUser.getEmail());

        emailVerificationTokenRepository.deleteByUser(existingUser);
        passwordResetTokenRepository.deleteByUser(existingUser);

        if (deletedByAdministrator && deletingAnotherUser) {

            deletionEmailNotifier.notifyAfterCommit(
                    existingUser.getEmail(),
                    existingUser.getName(),
                    "Cuenta de usuario",
                    existingUser.getName() + " " + existingUser.getLastName()
            );
        }

        userRepository.delete(existingUser);
    }

    @Override
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public boolean existsUserByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public UserResponseDTO saveRegisteredUser(UserRequestDTO dto) {

        User user = userMapper.toEntity(dto);

        user.setEmailVerified(false);

        if (user.getRole() == ERole.ROLE_RIDER) {
            user.setApprovalStatus(EApprovalStatus.PENDING);
        }

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> findPendingRiders() {

        return userRepository
                .findAllByRoleAndApprovalStatusAndEmailVerifiedTrue(
                        ERole.ROLE_RIDER,
                        EApprovalStatus.PENDING
                )
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional
    public UserResponseDTO decideRiderApproval(
            Long id,
            boolean approved
    ) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (user.getRole() != ERole.ROLE_RIDER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El usuario seleccionado no es un repartidor"
            );
        }

        if (user.getApprovalStatus() != EApprovalStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta solicitud ya fue resuelta"
            );
        }

        user.setApprovalStatus(
                approved
                        ? EApprovalStatus.APPROVED
                        : EApprovalStatus.REJECTED
        );

        User savedUser = userRepository.save(user);

        approvalEmailNotifier.notifyAfterCommit(
                user.getEmail(),
                user.getName(),
                "cuenta de repartidor",
                user.getName() + " " + user.getLastName(),
                approved
        );

        return userMapper.toResponse(savedUser);
    }
}
