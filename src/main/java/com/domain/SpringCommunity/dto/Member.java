package com.domain.SpringCommunity.dto;

import lombok.*;

@Data
/*
@Data 란 ?
아래 4가지 모든 기능을 포함하고 있는 어노테이션
@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
*/
public class Member {

    private String id;
    private String name;
    private String password;
    private String email;
}
