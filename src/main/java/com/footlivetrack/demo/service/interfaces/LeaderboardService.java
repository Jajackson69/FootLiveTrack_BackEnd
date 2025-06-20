// service/interfaces/LeaderboardService.java
package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.dto.LeaderboardEntryDTO;
import java.util.List;

public interface LeaderboardService {
    List<LeaderboardEntryDTO> getTopWinners(int limit);
}