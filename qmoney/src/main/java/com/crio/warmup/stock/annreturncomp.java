package com.crio.warmup.stock;

import java.util.Comparator;
import com.crio.warmup.stock.dto.AnnualizedReturn;

public class annreturncomp implements Comparator<AnnualizedReturn> {

    @Override
    public int compare(AnnualizedReturn s1, AnnualizedReturn s2) {
        // TODO Auto-generated method stub
        if(s1.getAnnualizedReturn()>s2.getAnnualizedReturn())
        return -1;
        else if (s1.getAnnualizedReturn()<s2.getAnnualizedReturn())
        return 1;

        return 0;
    }
}

    
