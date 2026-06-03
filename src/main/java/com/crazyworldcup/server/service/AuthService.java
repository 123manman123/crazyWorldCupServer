package com.crazyworldcup.server.service;

import com.crazyworldcup.server.domain.dto.AdminLoginDTO;
import com.crazyworldcup.server.domain.dto.ForgotPasswordDTO;
import com.crazyworldcup.server.domain.dto.PasswordChangeDTO;
import com.crazyworldcup.server.domain.dto.UserLoginDTO;
import com.crazyworldcup.server.domain.dto.UserRegisterDTO;
import com.crazyworldcup.server.domain.vo.CurrentUserVO;
import com.crazyworldcup.server.domain.vo.LoginResultVO;

public interface AuthService {

    LoginResultVO register(UserRegisterDTO registerDTO);

    LoginResultVO userLogin(UserLoginDTO loginDTO);

    LoginResultVO adminLogin(AdminLoginDTO loginDTO);

    void forgotPassword(ForgotPasswordDTO forgotPasswordDTO);

    CurrentUserVO getCurrentUser();

    void logout();

    void changePassword(PasswordChangeDTO changeDTO);
}
