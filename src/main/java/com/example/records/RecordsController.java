package com.example.records;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RecordsController {
    private final JdbcTemplate jdbc;

    public RecordsController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String player, Model model, java.security.Principal principal) {
        model.addAttribute("accountName", principal.getName());
        String query = player == null ? "星河旅人" : player.trim();
        String error = query.isEmpty() ? "请输入示例玩家昵称。" :
            query.length() > 100 ? "昵称不能超过 100 个字符。" :
            (query.indexOf('<') >= 0 || query.indexOf('>') >= 0 || query.codePoints().anyMatch(Character::isISOControl))
                ? "昵称不能包含尖括号或控制字符。" : null;
        List<MatchRecord> matches = error != null ? List.of() : jdbc.query(
            "SELECT player, hero, mode, victory, kills, deaths, assists, played_at FROM match_record WHERE LOWER(player) = LOWER(?) ORDER BY played_at DESC, id DESC",
            (rs, row) -> new MatchRecord(rs.getString("player"), rs.getString("hero"), rs.getString("mode"),
                rs.getBoolean("victory"), rs.getInt("kills"), rs.getInt("deaths"), rs.getInt("assists"),
                rs.getTimestamp("played_at").toLocalDateTime()), query);
        long wins = matches.stream().filter(MatchRecord::victory).count();
        model.addAttribute("query", query);
        model.addAttribute("error", error);
        model.addAttribute("matches", matches);
        model.addAttribute("wins", wins);
        model.addAttribute("winRate", matches.isEmpty() ? 0 : Math.round(wins * 100.0 / matches.size()));
        return "index";
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String dataError(HttpServletRequest request, Model model) {
        String player = request.getParameter("player");
        model.addAttribute("query", player == null ? "星河旅人" : player);
        return "data-error";
    }
}
