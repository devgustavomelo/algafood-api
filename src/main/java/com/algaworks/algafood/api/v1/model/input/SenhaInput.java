package com.algaworks.algafood.api.v1.model.input;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class SenhaInput {

    @ApiModelProperty(value = "123", required = true)
    @NotBlank
    private String senhaAtual;

    @ApiModelProperty(value = "987", required = true)
    @NotBlank
    private String novaSenha;

}
