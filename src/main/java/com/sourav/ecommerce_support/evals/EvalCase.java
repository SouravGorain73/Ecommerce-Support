package com.sourav.ecommerce_support.evals;

import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@Getter
@Setter
@ToString
public class EvalCase {
	
	private String id;

    private String question;

    private String expectedAnswer;

    private String expectedBehavior;

    private List<String> expectedTool;

    private List<Map<String, Object>> expectedToolArgument;

    private String expectedSource;

}
