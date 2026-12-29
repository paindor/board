package com.temp.board;

import java.util.Date;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Board {

    private Long id;

    @NotBlank(message = "제목을 입력해 주세요.")
    @Size(max = 120, message = "제목은 120자 이내로 입력해 주세요.")
    private String title;

    @NotBlank(message = "내용을 입력해 주세요.")
    private String content;

    @NotBlank(message = "작성자를 입력해 주세요.")
    @Size(max = 30, message = "작성자는 30자 이내로 입력해 주세요.")
    private String author;

    private Date createdAt;
    private Date updatedAt;

    public Board(){}

    public Board(String title, String content) {
        this.title = title;
        this.content = content;
    }
}
