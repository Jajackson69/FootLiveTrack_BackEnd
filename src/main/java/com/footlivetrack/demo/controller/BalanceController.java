package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.BalanceOperationDTO;
import com.footlivetrack.demo.dto.BalanceResponseDTO;

import com.footlivetrack.demo.service.impl.BalanceServiceImpl;

import com.footlivetrack.demo.service.interfaces.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/balance")
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceService balanceService;

    @PostMapping("/add")
    public BalanceResponseDTO addFunds(@RequestBody BalanceOperationDTO dto) {
        User updated = balanceService.addFunds(dto.userId(), dto.amount());
        return new BalanceResponseDTO(updated.getBalance());
    }

    @PostMapping("/withdraw")
    public BalanceResponseDTO withdrawFunds(@RequestBody BalanceOperationDTO dto) {
        User updated = balanceService.withdrawFunds(dto.userId(), dto.amount());
        return new BalanceResponseDTO(updated.getBalance());
    }

    @GetMapping("/{userId}")
    public BalanceResponseDTO getBalance(@PathVariable Long userId) {
        double balance = balanceService.getBalance(userId);
        return new BalanceResponseDTO(balance);
    }
}
