-- 숏폼 미디어 파일 메타데이터. 파일은 S3에 있고 여기에는 위치(object_key)와 확인용 정보만 둔다.
-- id가 프론트에 내려가는 mediaId이고 shortform_media.media_id가 이 값을 가리킨다.
-- dev 서버는 ddl-auto=update라 자동으로 만들어지지만, 운영은 이 DDL로 만든다.
CREATE TABLE IF NOT EXISTS shortform_media_files (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    uploader_id        CHAR(36)     NOT NULL,
    media_type         VARCHAR(16)  NOT NULL COMMENT 'image | video',
    status             VARCHAR(16)  NOT NULL COMMENT 'pending | completed',
    original_file_name VARCHAR(255) NOT NULL,
    object_key         VARCHAR(255) NOT NULL COMMENT 'S3 객체 키. 주소는 저장하지 않는다',
    content_type       VARCHAR(100) NOT NULL,
    file_size          BIGINT       NOT NULL,
    upload_expires_at  DATETIME(6)  NOT NULL,
    completed_at       DATETIME(6)  NULL,
    created_at         DATETIME(6)  NOT NULL,
    updated_at         DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_shortform_media_files_object_key (object_key)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
