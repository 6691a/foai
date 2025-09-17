package kr.foai.service.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import kr.foai.domain.user.User;
import kr.foai.repository.user.UserRepository;
import kr.foai.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.Objects.requireNonNull;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final DateTimeUtil dateTimeUtil;

    @Transactional
    public void leave() throws AccessDeniedException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findByEmailAndDeletedAtIsNull(email).orElseThrow(
                () -> new UsernameNotFoundException("User not found")
        );
        user.leave(dateTimeUtil.now());
    }

    public User getUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailAndDeletedAtIsNull(email).orElseThrow(
                () -> new UsernameNotFoundException("User not found")
        );
    }

    public HttpSession createSession(HttpServletRequest httpServletRequest, User user) {
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        List.of(new SimpleGrantedAuthority(user.getRole().name()))
                );

        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        HttpSession session = httpServletRequest.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
        return session;
    }

    public User findById(Long id) {
        requireNonNull(id);
        return userRepository.findById(id).orElseThrow(
                () -> new UsernameNotFoundException("User not found")
        );
    }
}
