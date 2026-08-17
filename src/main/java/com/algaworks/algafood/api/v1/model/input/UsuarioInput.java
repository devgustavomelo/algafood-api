package com.algaworks.algafood.api.v1.model.input;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class UsuarioInput {

    @ApiModelProperty(value = "Gustavo", required = true)
    @NotBlank
    private String nome;

    @ApiModelProperty(value = "gustavo@gmail.com", required = true)
    @NotBlank
    @Email
    private String email;

}
