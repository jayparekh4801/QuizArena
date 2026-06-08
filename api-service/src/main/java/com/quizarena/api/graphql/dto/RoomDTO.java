package com.quizarena.api.graphql.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDTO {
    private String roomId;
    private String joinCode;
    private String status;
    private List<PlayerDTO> players;
    private QuestionViewDTO currentQuestion;
}