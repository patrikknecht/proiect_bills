package ro.utilitybills.users;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record UserRequest(
        @NotBlank(message = "numele este obligatoriu")
        @Size(max = 100, message = "numele are maximum 100 de caractere")
        String name,

        @NotBlank(message = "emailul este obligatoriu")
        @Email(message = "email invalid")
        @Size(max = 255, message = "emailul are maximum 255 de caractere")
        String email,

        // parola in clar; serverul o transforma in password_hash
        @NotBlank(message = "parola este obligatorie")
        @Size(min = 8, max = 100, message = "parola are intre 8 si 100 de caractere")
        String password
){

}
