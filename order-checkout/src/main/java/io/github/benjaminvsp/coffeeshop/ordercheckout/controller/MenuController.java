package io.github.benjaminvsp.coffeeshop.ordercheckout.controller;

import io.github.benjaminvsp.coffeeshop.ordercheckout.controller.model.MenuResponse;
import io.github.benjaminvsp.coffeeshop.ordercheckout.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/api/v1/menu")
    public MenuResponse getMenu() {
        return menuService.getMenu();
    }
}
