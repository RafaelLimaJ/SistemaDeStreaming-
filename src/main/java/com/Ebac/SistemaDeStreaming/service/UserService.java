package com.Ebac.SistemaDeStreaming.service;

import com.Ebac.SistemaDeStreaming.dto.UserRequestDTO;
import com.Ebac.SistemaDeStreaming.model.ProfileType;
import com.Ebac.SistemaDeStreaming.model.SubscriptionPlan;
import com.Ebac.SistemaDeStreaming.model.User;
import com.Ebac.SistemaDeStreaming.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(UserRequestDTO dto) {
        if (dto.getAge() < 0) {
            throw new IllegalArgumentException("A idade não pode ser negativa.");
        }

        if (dto.getIsSubscriber()) {
            if (dto.getAge() < 18) {
                throw new IllegalArgumentException("Um usuário assinante precisa ter mais que 18 anos.");
            }
            if (dto.getPlan() == null) {
                throw new IllegalArgumentException("O plano é obrigatório para usuários assinantes.");
            }

            User user = new User(dto.getName(), dto.getAge(), true, dto.getPlan());
            return userRepository.save(user);
        } else {
            if (dto.getSubscriberId() == null) {
                throw new IllegalArgumentException("Usuários não assinantes devem estar vinculados a uma conta de assinante.");
            }

            User subscriber = userRepository.findById(dto.getSubscriberId())
                    .orElseThrow(() -> new IllegalArgumentException("Assinante principal não encontrado com o ID fornecido."));

            if (!subscriber.isSubscriber()) {
                throw new IllegalArgumentException("O ID informado de assinante não pertence a um assinante.");
            }

            SubscriptionPlan plan = subscriber.getPlan();
            int currentLinkedCount = subscriber.getLinkedUsers().size();
            int maxAllowed = 0;

            if (plan == SubscriptionPlan.STANDARD) {
                maxAllowed = 2;
            } else if (plan == SubscriptionPlan.PREMIUM) {
                maxAllowed = 4;
            }

            if (currentLinkedCount >= maxAllowed) {
                throw new IllegalStateException("O limite de compartilhamento de contas para o plano " + plan + 
                        " foi atingido (máximo de " + maxAllowed + " usuários adicionais).");
            }

            User user = new User(dto.getName(), dto.getAge(), false, null);
            user.setSubscriber(subscriber);

            User savedUser = userRepository.save(user);
            subscriber.getLinkedUsers().add(savedUser);
            userRepository.save(subscriber);

            return savedUser;
        }
    }

    @Transactional
    public void deleteUser(Long userId, Long requestingUserId) {
        User userToDelete = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário a ser excluído não encontrado."));

        User requestingUser = userRepository.findById(requestingUserId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário solicitante não encontrado."));

        if (!requestingUser.isSubscriber()) {
            throw new SecurityException("Somente o usuário assinante pode realizar exclusão de usuários da conta.");
        }

        if (!userId.equals(requestingUserId)) {
            if (userToDelete.getSubscriber() == null || !userToDelete.getSubscriber().getId().equals(requestingUserId)) {
                throw new SecurityException("Você só pode excluir usuários vinculados à sua própria conta.");
            }
        }

        userRepository.delete(userToDelete);
    }

    @Transactional
    public User setAllowAdultContent(Long userId, Long subscriberId, boolean allowed) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        User subscriber = userRepository.findById(subscriberId)
                .orElseThrow(() -> new IllegalArgumentException("Assinante não encontrado."));

        if (!subscriber.isSubscriber()) {
            throw new SecurityException("Apenas o assinante principal pode alterar níveis de acesso.");
        }

        if (user.getSubscriber() == null || !user.getSubscriber().getId().equals(subscriberId)) {
            throw new SecurityException("Este perfil não está vinculado a sua conta de assinante.");
        }

        if (user.getProfileType() != ProfileType.ADOLESCENTE) {
            throw new IllegalArgumentException("Apenas perfis do tipo ADOLESCENTE podem ter a permissão de conteúdo adulto gerenciada. " +
                    "Perfis INFANTIL são sempre restritos e perfis ADULTO são sempre liberados.");
        }

        user.setAllowAdultContent(allowed);
        return userRepository.save(user);
    }

    public List<User> getLinkedUsers(Long subscriberId) {
        User subscriber = userRepository.findById(subscriberId)
                .orElseThrow(() -> new IllegalArgumentException("Assinante não encontrado."));
        if (!subscriber.isSubscriber()) {
            throw new IllegalArgumentException("O ID especificado não é de um usuário assinante.");
        }
        return userRepository.findBySubscriberId(subscriberId);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com ID: " + id));
    }
}
