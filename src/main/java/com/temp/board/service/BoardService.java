package com.temp.board.service;

import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.temp.board.Board;
import com.temp.board.mapper.BoardMapper;
import com.temp.board.proxy.Pagenation;

@Service
@Transactional(readOnly = true)
public class BoardService {
    private final BoardMapper mapper;

    public BoardService(BoardMapper mapper) {
        this.mapper = mapper;
    }

    public Map<String, Object> getList(int page) {
        Pagenation paging = new Pagenation(page, mapper.countAll());
        return Map.of("boards", mapper.listPage(paging.getSize(), paging.getOffSet()), "paging", paging);
    }

    public Board getBoard(long id) {
        Board board = mapper.findById(id);
        if (board == null) {
            throw new NoSuchElementException("게시글을 찾을 수 없습니다.");
        }
        return board;
    }

    @Transactional
    public long createBoard(Board board) {
        mapper.insertBoard(board);
        return board.getId();
    }

    @Transactional
    public void updateBoard(Board board) {
        if (mapper.updateBoard(board) == 0) {
            throw new NoSuchElementException("게시글을 찾을 수 없습니다.");
        }
    }

    @Transactional
    public void deleteBoard(long id) {
        mapper.deleteBoard(id);
    }
}
