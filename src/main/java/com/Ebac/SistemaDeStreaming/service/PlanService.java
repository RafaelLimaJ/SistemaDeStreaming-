package com.Ebac.SistemaDeStreaming.service;

import com.Ebac.SistemaDeStreaming.model.SubscriptionPlan;
import com.Ebac.SistemaDeStreaming.model.User;
import com.Ebac.SistemaDeStreaming.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanService {

    private final UserRepository userRepository;

    @Autowired
    public PlanService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User migratePlan(Long subscriberId, SubscriptionPlan newPlan) {
        User subscriber = userRepository.findById(subscriberId)
                .orElseThrow(() -> new IllegalArgumentException("Assinante não encontrado com o ID especificado."));

        if (!subscriber.isSubscriber()) {
            throw new IllegalArgumentException("Apenas usuários assinantes podem realizar migração de plano.");
        }

        SubscriptionPlan currentPlan = subscriber.getPlan();
        if (currentPlan == newPlan) {
            return subscriber;
        }

        boolean isDowngrade = currentPlan.getLevel() > newPlan.getLevel();

        if (isDowngrade) {
            subscriber.getLinkedUsers().clear();
        }

        subscriber.setPlan(newPlan);
        return userRepository.save(subscriber);
    }
}
