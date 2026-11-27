package com.example.entity;

import java.time.LocalDateTime;

/**
 * 登录用户，对应表 sys_user。
 * 只存放「登录 + 展示」需要的字段；password_hash 用完即清，绝不放进 Session。
 */
public class SysUser {

    private Long id;
    private String username;
    private String realName;
    private String passwordHash;
    private String role;
    private boolean enabled;
    private LocalDateTime lastLoginAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    /**
     * 页面显示用的名字：没填真实姓名时退回用户名。
     * JSP 里直接写 ${sessionScope.loginUser.displayName} 即可。
     */
    public String getDisplayName() {
        return realName == null || realName.trim().isEmpty() ? username : realName;
    }
}
