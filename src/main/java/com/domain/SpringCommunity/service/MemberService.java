package com.domain.SpringCommunity.service;

import com.domain.SpringCommunity.dto.Member;
import com.domain.SpringCommunity.mapper.MemberMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    // application.yaml 에 file.upload-dir 값을 그대로 사용
    @Value("${file.upload-dir}")
    private String uploadDir;

    public void 회원가입기능(Member member, MultipartFile profileImg){
        // 클라이언트가 작성한 비밀번호를 암호화 해서
        // sql 에 저장할 수 있도록 암호화 처리 작업

        // 암호화완료 라는 암호화 작업하여 소비자가 작성한 비밀번호를 가져와 변수에 임시저장한다.

        // 암호화 처리된 비밀번호는 복구하여 사람의 글자로 변경 할 수 없다.

        // $2a$10$cGYX5YKWHvfKFQWHUC.QSeW5/jO6B9pXwPnoMGEXi8rtJJkO5bwli
        // 비밀번호 5회 이상 틀릴경우 계정 잠기거나 일시정지되어 몇 초 후 다시 비밀번호 입력 하세요
        // BCrypto 암호화가 생성되며 비밀번호 찾기 이전에는 db에서 가져올 수 있었지만
        // 이제는 새 비밀번호를 입력해야 한다.
        String 암호화완료 = passwordEncoder.encode(member.getPassword());
        // 암호화 처리 완료된 변수로 비밀번호 변경 한 후
        member.setPassword(암호화완료);

        // 사용자가 프로필 이미지를 첨
        if(profileImg != null && !profileImg.isEmpty()){
            String 저장된파일이름 = 프로필이미지저장(profileImg);
            member.setProfileImage(저장된파일이름);
        }

        // sql 에 최종 저장한다.
        memberMapper.insertMember(member);
    }
    private  String 프로필이미지저장(MultipartFile file){
        // 여러 사용자가 같은 이름으로 이미지를 올려도 겹치지 않도록
        // UUID 무작위 고유값을 파일이름에 붙여서 새 파일이름으로 생성하고 저장
        String 원본파일이름 = file.getOriginalFilename();
        String 저장파일이름 = UUID.randomUUID() + "-" + 원본파일이름;

        try{
            // 절대 경로 형태의 기준으로 이미지 저장하도록 세팅
            File 저장폴더 = new File(uploadDir).getAbsoluteFile();
            // 저장 폴더가 없으면 새로 생성
            if(!저장폴더.exists()) 저장폴더.mkdirs();
            File 저장파일 = new File(저장폴더,저장파일이름);
            file.transferTo(저장파일); // 업로드된 파일을 실제 서버 디스크에 저장

        }catch(IOException e){
            throw new RuntimeException("프로필 이미지 업로드 중 오류가 발생하였습니다.",e);
        }

        return 저장파일이름;
    }

    /*
    * 로그인 기능
    아이디로 회원을 조회 한 뒤,
    사용자가 입력한 비밀번호와 DB에 암호화되어 저장된 비밀번호 비교
    * 일치하면 회원정보를 반환하고, 일지하지 않으면 null반환
     */


    public Member 로그인기능(Member member){
        // 클라이엍느가 작성한 id로 유저가 존재하는지 sql조회
        Member db멤버 = memberMapper.findById(member.getId());

        //아이디가 존재하지 않는 경우
        // if else for문 구문에서 {}내부에 존재하는 코드가 한줄일 경우 {} 생략해서 작성 가능
        if (db멤버 == null) return null;

        //아이디가 존재하고 입력한 비밀번호화 암호화된 비밀번호 비교
        // matches(클라이언트가 작성한 비밀번호, DB에 저장된 암호화된 비밀번호)
        // 클라이언트가 작성한 비밀번호를 암호화 처리하여 DB에 저장된 비밀번호와
        // 일피하는지 확인하고, 확인결과를 비밀번호 일지 라는 변수에 담아서 저장
        boolean 비밀번호일치 = passwordEncoder.matches(
                member.getPassword(),
                db멤버.getPassword()
        );

        //비밀번호 일치가 다르다면
        if (!비밀번호일치) return null;

        //아이디에 존재하는 비밀번호가 맞다면
        return db멤버;
    }
}

