DROP TABLE IF EXISTS rumsyu; 

CREATE TABLE rumsyu( 
    kkiym text NOT NULL
    , tancd text NOT NULL
    , colno INTEGER NOT NULL
    , sgyodate DATE NOT NULL
    , nipbrityp text
    , prjcttyp text
    , prjctno text NOT NULL
    , jcuno text NOT NULL
    , jcugyono text NOT NULL
    , hiyoftnbmncd text
    , sgyotyp1 text NOT NULL
    , sgyotyp2 text NOT NULL
    , sgyotyp3 text
    , sgyotime NUMERIC (10, 2)
    , note text
    , trkdtm TIMESTAMP (6) WITHOUT TIME ZONE
    , trkusrid text
    , upddtm TIMESTAMP (6) WITHOUT TIME ZONE
    , updusrid text
    , PRIMARY KEY ( 
        kkiym
        , tancd
        , colno
        , sgyodate
        , prjctno
        , jcuno
        , jcugyono
        , sgyotyp1
        , sgyotyp2
    )
); 

DROP SEQUENCE IF EXISTS detail_seq;

CREATE SEQUENCE detail_seq START 1;

DROP TABLE IF EXISTS myk_config; 

CREATE TABLE myk_config( 
    config_key text NOT NULL
    , config_value text
    , note text
    , PRIMARY KEY (config_key)
); 

DROP TABLE IF EXISTS myk_batch_result; 

CREATE TABLE myk_batch_result( 
    job_execution_id bigint NOT NULL
    , start_time TIMESTAMP (6) WITHOUT TIME ZONE
    , end_time TIMESTAMP (6) WITHOUT TIME ZONE
    , status VARCHAR (10)
    , exit_code VARCHAR (2500)
    , exit_message VARCHAR (2500)
    , last_updated TIMESTAMP (6) WITHOUT TIME ZONE
    , kkiym text
    , note text
    , PRIMARY KEY (job_execution_id)
); 

DROP TABLE IF EXISTS myk_batch_result_detail; 

CREATE TABLE myk_batch_result_detail( 
    result_detail_id serial NOT NULL
    , job_execution_id bigint NOT NULL
    , file_path text
    , file_name text
    , data_count INT DEFAULT 0
    , message_type INT DEFAULT 0
    , message text
    , PRIMARY KEY (result_detail_id)
);
