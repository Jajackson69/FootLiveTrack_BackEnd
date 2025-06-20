// controller/ws/LeaderboardWebSocketController.java
package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.LeaderboardEntryDTO;
import com.footlivetrack.demo.service.interfaces.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class LeaderboardWebSocketController {

    private final LeaderboardService leaderboardService;
    private final SimpMessagingTemplate messagingTemplate;

    // Periodic leaderboard push (every 10 seconds for demo)
    @Scheduled(fixedRate = 10000)
    public void broadcastLeaderboard() {
        List<LeaderboardEntryDTO> topWinners = leaderboardService.getTopWinners(10);
        messagingTemplate.convertAndSend("/topic/leaderboard", topWinners);
    }
}
