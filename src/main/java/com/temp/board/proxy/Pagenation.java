package com.temp.board.proxy;

import lombok.Getter;

@Getter
public class Pagenation {
    public static final int PAGE_SIZE = 10;
    public static final int BLOCK_SIZE = 5;

    private int totalCnt;
    private int totalPage;
    private int currPage;
    private int start;
    private int end;


    public Pagenation(int reqPage , int totalCnt){
        this.totalCnt = totalCnt;

        totalPage = Math.max(1, Math.ceilDiv(totalCnt, PAGE_SIZE));

        currPage = Math.max(1, Math.min(reqPage, totalPage));

        start = (currPage -1 )/ BLOCK_SIZE * BLOCK_SIZE + 1;

        end = Math.min(start + BLOCK_SIZE -1 , totalPage);


    }
    
    public int getOffSet(){
        return (currPage - 1 ) * PAGE_SIZE;

    }

    public int getSize(){ return PAGE_SIZE; }

}
