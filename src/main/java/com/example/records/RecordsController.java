package com.example.records;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RecordsController {
    private final JdbcTemplate jdbc;

    public RecordsController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "") String player, Model model) {
        String query = player.trim();
        List<MatchRecord> matches = query.isEmpty() ? List.of() : jdbc.query(
            "SELECT player, hero, mode, victory, kills, deaths, assists, played_at FROM match_record WHERE LOWER(player) = LOWER(?) ORDER BY played_at DESC, id DESC",
            (rs, row) -> new MatchRecord(rs.getString("player"), rs.getString("hero"), rs.getString("mode"),
                rs.getBoolean("victory"), rs.getInt("kills"), rs.getInt("deaths"), rs.getInt("assists"),
                rs.getTimestamp("played_at").toLocalDateTime()), query);
        long wins = matches.stream().filter(MatchRecord::victory).count();
        model.addAttribute("query", query);
        model.addAttribute("matches", matches);
        model.addAttribute("wins", wins);
        model.addAttribute("winRate", matches.isEmpty() ? 0 : Math.round(wins * 100.0 / matches.size()));
        return "index";
    }
}
