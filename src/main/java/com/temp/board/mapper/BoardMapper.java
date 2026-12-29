package com.temp.board.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.temp.board.Board;

@Mapper
public interface BoardMapper {
    
    int countAll();

    List<Board> listPage( @Param("size") int size ,
                          @Param("offset") int offset);
    
    Board findById(long id);

    int insertBoard(Board board);
    int updateBoard(Board board);
    int deleteBoard(long id);




}
