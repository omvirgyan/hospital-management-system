package com.omvir.hospital.auth.dto.response;

import com.omvir.hospital.auth.enums.Role;
import com.omvir.hospital.auth.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserResponse {

    private Long id;
    private Long profileId;
    private String email;
    private Role role;
    private Status status;
    private LocalDateTime lastLoginAt;

}
