package io.github.ehdnd.crud.web.member.dto;

import io.github.ehdnd.crud.domain.member.Member;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberPasswordUpdateRequest(

    @NotBlank
    String currentPassword,

    @NotBlank
    @Size(min = Member.PASSWORD_MIN_LENGTH, max = Member.PASSWORD_MAX_LENGTH)
    String newPassword
) {

}
