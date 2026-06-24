package com.algaworks.algafood.core.validation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.validation.BeanPropertyBindingResult;

@AllArgsConstructor
@Getter
public class ValidacaoException extends RuntimeException {

    private BeanPropertyBindingResult bindingResult;

}
