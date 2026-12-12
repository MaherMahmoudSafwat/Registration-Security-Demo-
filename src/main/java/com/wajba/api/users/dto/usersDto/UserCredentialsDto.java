package com.wajba.api.users.dto.usersDto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.Locale;

@Builder
@Schema(description = "Login credentials of the new account.")
public record UserCredentialsDto
        (
                @NotBlank(message = "The email is required.")
                @Size(max = 255, message = "The email must be at most 255 characters.")
                @Pattern(
                        regexp = "^(?=.{1,254}$)(?=[^@]{1,64}@)"
                                + "[A-Za-z0-9]+([._%+-][A-Za-z0-9]+)*"
                                + "@([A-Za-z0-9]([A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,24}$",
                        message = "The email must look like name@example.com, with a domain ending such as .com."
                )
                @Schema(description = "Email address used to log in. It must end with a domain extension such as .com. "
                        + "It is trimmed and converted to lower case, so Sara@X.com and sara@x.com are the same account.",
                        example = "sara@example.com")
                String email,
                @NotBlank(message = "The password is required.")
                @Size(min = 8, max = 72, message = "The password must be between 8 and 72 characters.")
                @Pattern(
                        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])[\\x21-\\x7E]+$",
                        message = "The password must contain a lowercase letter, an uppercase letter, a digit and a symbol, use only English letters, digits and symbols, and have no spaces."
                )
                @Schema(description = "Password, 8 to 72 characters. It needs a lowercase letter, an uppercase letter, a digit and a symbol, "
                        + "using only English letters, digits and symbols (no spaces). Stored only as a BCrypt hash and never returned.",
                        example = "Str0ngPass!23", format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
                String password,
                @NotBlank(message = "The confirm password is required.")
                @Size(max = 72, message = "The confirm password must be at most 72 characters.")
                @Schema(description = "Must be exactly equal to `password`.", example = "Str0ngPass!23",
                        format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
                String confirmPassword,

                @NotBlank(message = "The phone number is required.")
                @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "The phone number must be in international format, like +201001234567.")
                @Schema(description = "Mobile number in international (E.164) format: a plus sign, the country code, then the number, with no spaces.",
                        example = "+201001234567")
                String phoneNumber
        )
{
    // Runs before validation: " Sara@Gmail.COM " is stored and compared as "sara@gmail.com".
    // The password fields are deliberately left untouched.
    public UserCredentialsDto {
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }
}