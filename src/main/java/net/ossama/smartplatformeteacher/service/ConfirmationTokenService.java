package net.ossama.smartplatformeteacher.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import net.ossama.smartplatformeteacher.Model.User.ConfirmationToken;
import net.ossama.smartplatformeteacher.repository.ConfirmationTokenRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConfirmationTokenService {

    private final ConfirmationTokenRepository confirmationTokenRepository;

    public void saveConfirmationToken(ConfirmationToken token) {
        confirmationTokenRepository.save(token);
    }

    public Optional<ConfirmationToken> getToken(String token) {
        return confirmationTokenRepository.findByToken(token);
    }

    @Transactional
    public void setConfirmedAt(String token) {
        confirmationTokenRepository.findByToken(token).ifPresent(t -> {
            t.setConfirmedAt(LocalDateTime.now());
            confirmationTokenRepository.save(t);
        });
    }






}

