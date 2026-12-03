package com.example.records;

import java.time.LocalDateTime;

public record MatchRecord(String player, String hero, String mode, boolean victory,
                          int kills, int deaths, int assists, LocalDateTime playedAt) {}
