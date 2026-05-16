package com.book.service;

import com.book.dto.LoginDTO;
import com.book.dto.RegisterDTO;
import com.book.vo.UserVO;

public interface AuthService {

    UserVO login(LoginDTO dto, String ip);

    UserVO register(RegisterDTO dto);

    void logout();

    UserVO getCurrentUser();

    void initAdminPassword();
}
