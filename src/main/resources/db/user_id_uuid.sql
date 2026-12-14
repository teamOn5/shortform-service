-- 판매자·회원 ID를 Gateway의 계정 UUID(CHAR(36))로 바꾼다.
-- 기존 숫자 ID는 UUID로 바꿀 수 없으므로, 개발 DB의 테스트 데이터를 먼저 지운 뒤 실행한다.
ALTER TABLE shortforms            MODIFY seller_id   CHAR(36) NOT NULL;
ALTER TABLE shortform_list_read   MODIFY seller_id   CHAR(36) NOT NULL;
ALTER TABLE shortform_comments    MODIFY user_id     CHAR(36) NOT NULL;
ALTER TABLE shortform_likes       MODIFY user_id     CHAR(36) NOT NULL;
ALTER TABLE shortform_media_files MODIFY uploader_id CHAR(36) NOT NULL;
