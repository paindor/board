package com.temp.board.controller;

import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.temp.board.Board;
import com.temp.board.service.BoardService;

import jakarta.validation.Valid;

@Controller
public class BoardController {
    private final BoardService service;

    public BoardController(BoardService service) {
        this.service = service;
    }

    @InitBinder("board")
    void bindBoard(WebDataBinder binder) {
        binder.setAllowedFields("title", "author", "content");
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/board";
    }

    @GetMapping("/board")
    public String getList(@RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        model.addAllAttributes(service.getList(page));
        return "board/list";
    }

    @GetMapping("/board/{id}")
    public String getDetail(@PathVariable("id") long id,
                            @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("board", service.getBoard(id));
        model.addAttribute("page", page);
        return "board/detail";
    }

    @GetMapping("/board/create")
    public String goCreate(@RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("board", new Board());
        model.addAttribute("page", page);
        return "board/create";
    }

    @PostMapping("/board/create")
    public String createBoard(@Valid @ModelAttribute("board") Board board, BindingResult result,
                              @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("page", page);
            return "board/create";
        }
        long id = service.createBoard(board);
        return "redirect:/board/" + id + "?page=1";
    }

    @GetMapping("/board/{id}/update")
    public String goUpdate(@PathVariable("id") long id,
                           @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("board", service.getBoard(id));
        model.addAttribute("page", page);
        return "board/update";
    }

    @PostMapping("/board/{id}/update")
    public String updateBoard(@PathVariable("id") long id, @Valid @ModelAttribute("board") Board board,
                              BindingResult result,
                              @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        board.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("page", page);
            return "board/update";
        }
        service.updateBoard(board);
        return "redirect:/board/" + id + "?page=" + page;
    }

    @PostMapping("/board/{id}/delete")
    public String deleteBoard(@PathVariable("id") long id,
                              @RequestParam(name = "page", defaultValue = "1") int page) {
        service.deleteBoard(id);
        return "redirect:/board?page=" + page;
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String missingBoard() {
        return "board/missing";
    }
}
