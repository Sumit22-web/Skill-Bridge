package com.skillbridge.ui;

import com.skillbridge.service.AuthService;
import com.skillbridge.service.SkillService;
import java.awt.Window;

public interface AppContext {
    AuthService.User user();
    AuthService authService();
    SkillService skillService();
    void navigate(String page);
    void navigateToExplore(String searchQuery);
    void navigateToMessages(int peerId);
    void refreshUser();
    void refreshBadges();
    Window window();
}
