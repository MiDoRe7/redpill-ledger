package com.midoredpill.ledger.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GameController {
    @GetMapping("/api/games")
    public List<String> getGameList() {
        return List.of("원신", "붕괴:스타레일", "젠레스 존 제로", "붕괴3rd");
    }
}
