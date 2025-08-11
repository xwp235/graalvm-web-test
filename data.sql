drop table if exists mooc_users_roles;
drop table if exists mooc_roles;
drop table if exists mooc_users;

CREATE TABLE IF NOT EXISTS mooc_roles (
                                          id SERIAL PRIMARY KEY,
                                          role_name VARCHAR(50) NOT NULL,
    CONSTRAINT uk_mooc_roles_role_name UNIQUE (role_name)
    );

CREATE TABLE IF NOT EXISTS mooc_users (
                                          id SERIAL PRIMARY KEY,
                                          account_non_expired BOOLEAN NOT NULL,
                                          account_non_locked BOOLEAN NOT NULL,
                                          credentials_non_expired BOOLEAN NOT NULL,
                                          email VARCHAR(254) NOT NULL,
    enabled BOOLEAN NOT NULL,
    mobile VARCHAR(11) NOT NULL,
    name VARCHAR(50) NOT NULL,
    password_hash VARCHAR(80) NOT NULL,
    username VARCHAR(50) NOT NULL,
    using_mfa bool,
    mfa_key varchar(200),
    CONSTRAINT uk_mooc_users_username UNIQUE (username),
    CONSTRAINT uk_mooc_users_mobile UNIQUE (mobile),
    CONSTRAINT uk_mooc_users_email UNIQUE (email)
    );

CREATE TABLE IF NOT EXISTS mooc_users_roles (
                                                user_id INT NOT NULL,
                                                role_id INT NOT NULL,
                                                PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_users_roles_user_id_mooc_users_id
    FOREIGN KEY (user_id) REFERENCES mooc_users (id),
    CONSTRAINT fk_users_roles_role_id_mooc_roles_id
    FOREIGN KEY (role_id) REFERENCES mooc_roles (id)
    );

insert into mooc_users(username, name, mobile, password_hash, enabled, account_non_expired, account_non_locked, credentials_non_expired, using_mfa, mfa_key, email)
values ('user', 'Zhang San', '13012341234', '{bcrypt}$2a$10$3oQk9Cz/tHImj6j.VC6Kbe4vR7/yxS6YwJW6e5T9x3jn7d1HU7hre', true, true, true, true, true, 'eCxBE0TPeY21hQuYsRoxNKcFssmBg4kKNaWDX2BvTdbOpnj9F3332aXRb8zDOkqbXfElnLMfO3JOAKh+UK9XFh+ntfqJIOsne1Yx4a8s+CxVa+7QMGogeg8daLq3/g3dzxj1qlMlMJjq6vKvQhqHJ0R0Md28xjNnh1aiBEvdWc4=', 'wpcfan@163.com'),
       ('admin', 'Li Si', '13812341234', '{SHA-1}5baa61e4c9b93f3f0682250b6cf8331b7ee68fd8', true, true, true, true,
        false,
        'rehYvKWW6k+qhuGrjDUUHmVA5YTLPu0q1l4yKmPfkihVJZd+iLl+iqT34JVUPi/RnxQfcAgfhZAlr6jLtmeg8YqKRBsdbTZT+v5Cgf6a+aMSDt8Ig4RtrSo+HLgnqRDDZfK9EKtedN5pFrIy0bxap3v2POGm2/4WlH3l6DbDUjA=', 'lisi@local.dev');
insert into mooc_roles(role_name) values ('ROLE_USER'), ('ROLE_ADMIN');
insert into mooc_users_roles(user_id, role_id) values (1, 1), (1, 2), (2, 1);
