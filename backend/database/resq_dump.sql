--
-- PostgreSQL database dump
--


-- Dumped from database version 17.6
-- Dumped by pg_dump version 17.6

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

ALTER TABLE IF EXISTS ONLY public.sos_alert DROP CONSTRAINT IF EXISTS sos_alert_user_id_fkey;
ALTER TABLE IF EXISTS ONLY public.sharing_session DROP CONSTRAINT IF EXISTS sharing_session_viewer_id_fkey;
ALTER TABLE IF EXISTS ONLY public.sharing_session DROP CONSTRAINT IF EXISTS sharing_session_owner_id_fkey;
ALTER TABLE IF EXISTS ONLY public.report_media DROP CONSTRAINT IF EXISTS report_media_report_id_fkey;
ALTER TABLE IF EXISTS ONLY public.report_like DROP CONSTRAINT IF EXISTS report_like_user_id_fkey;
ALTER TABLE IF EXISTS ONLY public.report_like DROP CONSTRAINT IF EXISTS report_like_report_id_fkey;
ALTER TABLE IF EXISTS ONLY public.report_comment DROP CONSTRAINT IF EXISTS report_comment_user_id_fkey;
ALTER TABLE IF EXISTS ONLY public.report_comment DROP CONSTRAINT IF EXISTS report_comment_report_id_fkey;
ALTER TABLE IF EXISTS ONLY public.refresh_token DROP CONSTRAINT IF EXISTS refresh_token_user_id_fkey;
ALTER TABLE IF EXISTS ONLY public.notification DROP CONSTRAINT IF EXISTS notification_user_id_fkey;
ALTER TABLE IF EXISTS ONLY public.notification DROP CONSTRAINT IF EXISTS notification_sender_id_fkey;
ALTER TABLE IF EXISTS ONLY public.incident_report DROP CONSTRAINT IF EXISTS incident_report_user_id_fkey;
ALTER TABLE IF EXISTS ONLY public.friendship DROP CONSTRAINT IF EXISTS friendship_requester_id_fkey;
ALTER TABLE IF EXISTS ONLY public.friendship DROP CONSTRAINT IF EXISTS friendship_addressee_id_fkey;
ALTER TABLE IF EXISTS ONLY public.emergency_contact DROP CONSTRAINT IF EXISTS emergency_contact_user_id_fkey;
DROP INDEX IF EXISTS public.user_username_key;
DROP INDEX IF EXISTS public.user_phone_number_key;
DROP INDEX IF EXISTS public.user_email_key;
DROP INDEX IF EXISTS public.sos_alert_user_id_idx;
DROP INDEX IF EXISTS public.sos_alert_status_created_at_idx;
DROP INDEX IF EXISTS public.sharing_session_viewer_id_idx;
DROP INDEX IF EXISTS public.sharing_session_owner_id_idx;
DROP INDEX IF EXISTS public.report_media_report_id_idx;
DROP INDEX IF EXISTS public.report_like_user_id_idx;
DROP INDEX IF EXISTS public.report_like_report_id_user_id_key;
DROP INDEX IF EXISTS public.report_comment_report_id_created_at_idx;
DROP INDEX IF EXISTS public.refresh_token_user_id_idx;
DROP INDEX IF EXISTS public.notification_user_id_idx;
DROP INDEX IF EXISTS public.notification_sender_id_idx;
DROP INDEX IF EXISTS public.incident_report_user_id_idx;
DROP INDEX IF EXISTS public.incident_report_status_idx;
DROP INDEX IF EXISTS public.incident_report_latitude_longitude_idx;
DROP INDEX IF EXISTS public.incident_report_created_at_idx;
DROP INDEX IF EXISTS public.incident_report_category_idx;
DROP INDEX IF EXISTS public.friendship_requester_id_idx;
DROP INDEX IF EXISTS public.friendship_requester_id_addressee_id_key;
DROP INDEX IF EXISTS public.friendship_addressee_id_idx;
DROP INDEX IF EXISTS public.facility_type_idx;
DROP INDEX IF EXISTS public.facility_latitude_longitude_idx;
DROP INDEX IF EXISTS public.emergency_contact_user_id_idx;
ALTER TABLE IF EXISTS ONLY public."user" DROP CONSTRAINT IF EXISTS user_pkey;
ALTER TABLE IF EXISTS ONLY public.sos_alert DROP CONSTRAINT IF EXISTS sos_alert_pkey;
ALTER TABLE IF EXISTS ONLY public.sharing_session DROP CONSTRAINT IF EXISTS sharing_session_pkey;
ALTER TABLE IF EXISTS ONLY public.report_media DROP CONSTRAINT IF EXISTS report_media_pkey;
ALTER TABLE IF EXISTS ONLY public.report_like DROP CONSTRAINT IF EXISTS report_like_pkey;
ALTER TABLE IF EXISTS ONLY public.report_comment DROP CONSTRAINT IF EXISTS report_comment_pkey;
ALTER TABLE IF EXISTS ONLY public.refresh_token DROP CONSTRAINT IF EXISTS refresh_token_pkey;
ALTER TABLE IF EXISTS ONLY public.notification DROP CONSTRAINT IF EXISTS notification_pkey;
ALTER TABLE IF EXISTS ONLY public.incident_report DROP CONSTRAINT IF EXISTS incident_report_pkey;
ALTER TABLE IF EXISTS ONLY public.guide DROP CONSTRAINT IF EXISTS guide_pkey;
ALTER TABLE IF EXISTS ONLY public.friendship DROP CONSTRAINT IF EXISTS friendship_pkey;
ALTER TABLE IF EXISTS ONLY public.facility DROP CONSTRAINT IF EXISTS facility_pkey;
ALTER TABLE IF EXISTS ONLY public.emergency_contact DROP CONSTRAINT IF EXISTS emergency_contact_pkey;
ALTER TABLE IF EXISTS ONLY public._prisma_migrations DROP CONSTRAINT IF EXISTS _prisma_migrations_pkey;
DROP TABLE IF EXISTS public."user";
DROP TABLE IF EXISTS public.sos_alert;
DROP TABLE IF EXISTS public.sharing_session;
DROP TABLE IF EXISTS public.report_media;
DROP TABLE IF EXISTS public.report_like;
DROP TABLE IF EXISTS public.report_comment;
DROP TABLE IF EXISTS public.refresh_token;
DROP TABLE IF EXISTS public.notification;
DROP TABLE IF EXISTS public.incident_report;
DROP TABLE IF EXISTS public.guide;
DROP TABLE IF EXISTS public.friendship;
DROP TABLE IF EXISTS public.facility;
DROP TABLE IF EXISTS public.emergency_contact;
DROP TABLE IF EXISTS public._prisma_migrations;
DROP TYPE IF EXISTS public.user_role;
DROP TYPE IF EXISTS public.sos_status;
DROP TYPE IF EXISTS public.sos_category;
DROP TYPE IF EXISTS public.report_status;
DROP TYPE IF EXISTS public.notification_type;
DROP TYPE IF EXISTS public.media_type;
DROP TYPE IF EXISTS public.incident_category;
DROP TYPE IF EXISTS public.guide_category;
DROP TYPE IF EXISTS public.friendship_status;
DROP TYPE IF EXISTS public.facility_type;
--
-- Name: facility_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.facility_type AS ENUM (
    'POLICE',
    'HOSPITAL',
    'CLINIC',
    'FIRE_STATION',
    'BUS_STOP',
    'TRAIN_STATION'
);


--
-- Name: friendship_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.friendship_status AS ENUM (
    'PENDING',
    'ACCEPTED',
    'REJECTED'
);


--
-- Name: guide_category; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.guide_category AS ENUM (
    'SAFETY',
    'FIRST_AID',
    'DISASTER',
    'EMERGENCY',
    'LEGAL'
);


--
-- Name: incident_category; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.incident_category AS ENUM (
    'CRIME',
    'ACCIDENT',
    'FIRE',
    'MEDICAL',
    'DISASTER',
    'SUSPICIOUS',
    'OTHER',
    'HARASSMENT',
    'PUBLIC_FACILITY'
);


--
-- Name: media_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.media_type AS ENUM (
    'IMAGE',
    'VIDEO'
);


--
-- Name: notification_type; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.notification_type AS ENUM (
    'REPORT',
    'FRIEND_REQUEST',
    'FRIEND_ACCEPTED',
    'SHARE_SESSION',
    'SYSTEM',
    'SOS_ALERT',
    'SHARE_ARRIVED'
);


--
-- Name: report_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.report_status AS ENUM (
    'SUBMITTED',
    'IN_REVIEW',
    'FORWARDED',
    'RESOLVED',
    'REJECTED'
);


--
-- Name: sos_category; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.sos_category AS ENUM (
    'POLICE',
    'MEDICAL',
    'FIRE'
);


--
-- Name: sos_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.sos_status AS ENUM (
    'ACTIVE',
    'RESOLVED',
    'CANCELLED'
);


--
-- Name: user_role; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.user_role AS ENUM (
    'USER',
    'ADMIN'
);


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: _prisma_migrations; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public._prisma_migrations (
    id character varying(36) NOT NULL,
    checksum character varying(64) NOT NULL,
    finished_at timestamp with time zone,
    migration_name character varying(255) NOT NULL,
    logs text,
    rolled_back_at timestamp with time zone,
    started_at timestamp with time zone DEFAULT now() NOT NULL,
    applied_steps_count integer DEFAULT 0 NOT NULL
);


--
-- Name: emergency_contact; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.emergency_contact (
    id text NOT NULL,
    user_id text NOT NULL,
    contact_name character varying(255) NOT NULL,
    phone_number character varying(20) NOT NULL,
    priority smallint NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: facility; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.facility (
    id text NOT NULL,
    name character varying(255) NOT NULL,
    type public.facility_type NOT NULL,
    address text,
    phone character varying(30),
    latitude numeric(10,7) NOT NULL,
    longitude numeric(10,7) NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp(3) without time zone NOT NULL
);


--
-- Name: friendship; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.friendship (
    id text NOT NULL,
    requester_id text NOT NULL,
    addressee_id text NOT NULL,
    status public.friendship_status NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp(3) without time zone NOT NULL
);


--
-- Name: guide; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.guide (
    id text NOT NULL,
    title character varying(255) NOT NULL,
    category public.guide_category NOT NULL,
    content text NOT NULL,
    thumbnail text,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp(3) without time zone NOT NULL
);


--
-- Name: incident_report; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.incident_report (
    id text NOT NULL,
    user_id text NOT NULL,
    category public.incident_category NOT NULL,
    title character varying(255) NOT NULL,
    description text,
    latitude numeric(10,7) NOT NULL,
    longitude numeric(10,7) NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp(3) without time zone NOT NULL,
    is_anonymous boolean DEFAULT false NOT NULL,
    status public.report_status DEFAULT 'SUBMITTED'::public.report_status NOT NULL,
    status_note text
);


--
-- Name: notification; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notification (
    id text NOT NULL,
    user_id text NOT NULL,
    sender_id text,
    type public.notification_type NOT NULL,
    title character varying(255) NOT NULL,
    message text NOT NULL,
    is_read boolean NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: refresh_token; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.refresh_token (
    id text NOT NULL,
    user_id text NOT NULL,
    token text NOT NULL,
    expires_at timestamp(3) without time zone NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: report_comment; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.report_comment (
    id text NOT NULL,
    report_id text NOT NULL,
    user_id text NOT NULL,
    content character varying(500) NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: report_like; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.report_like (
    id text NOT NULL,
    report_id text NOT NULL,
    user_id text NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: report_media; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.report_media (
    id text NOT NULL,
    report_id text NOT NULL,
    media_url text NOT NULL,
    media_type public.media_type NOT NULL,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: sharing_session; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sharing_session (
    id text NOT NULL,
    owner_id text NOT NULL,
    viewer_id text NOT NULL,
    is_active boolean NOT NULL,
    started_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    ended_at timestamp(3) without time zone,
    destination_latitude numeric(10,7),
    destination_longitude numeric(10,7),
    destination_name character varying(255),
    expires_at timestamp(3) without time zone
);


--
-- Name: sos_alert; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sos_alert (
    id text NOT NULL,
    user_id text NOT NULL,
    category public.sos_category NOT NULL,
    status public.sos_status DEFAULT 'ACTIVE'::public.sos_status NOT NULL,
    latitude numeric(10,7) NOT NULL,
    longitude numeric(10,7) NOT NULL,
    message text,
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    resolved_at timestamp(3) without time zone
);


--
-- Name: user; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public."user" (
    id text NOT NULL,
    full_name character varying(255) NOT NULL,
    username character varying(100) NOT NULL,
    email character varying(255) NOT NULL,
    phone_number character varying(20) NOT NULL,
    password character varying(255) NOT NULL,
    profile_picture text,
    role public.user_role NOT NULL,
    is_verified boolean NOT NULL,
    last_latitude numeric(10,7),
    last_longitude numeric(10,7),
    created_at timestamp(3) without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamp(3) without time zone NOT NULL,
    location_updated_at timestamp(3) without time zone
);


--
-- Data for Name: _prisma_migrations; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public._prisma_migrations (id, checksum, finished_at, migration_name, logs, rolled_back_at, started_at, applied_steps_count) FROM stdin;
d92ee9c3-17be-40bc-93fd-5d44e88c1f96	93d45a864823c2045a60d855fdb7dda10c16a1913878e1441fdd44424e9e41f4	2026-11-29 02:42:59.308372+07	20261020081336_init	\N	\N	2026-11-29 02:42:59.262931+07	1
4800afdf-da7c-49e0-b756-293875a0033a	0ff611a9bd15686c2fb69fef4333b4b25660da9098175541b7e834c093c05988	2026-11-29 02:42:59.336099+07	20261026053638_resq_extend_schema	\N	\N	2026-11-29 02:42:59.308797+07	1
\.


--
-- Data for Name: emergency_contact; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.emergency_contact (id, user_id, contact_name, phone_number, priority, created_at) FROM stdin;
6afa62bd-5817-4853-b7ec-0ea37dd8bc7e	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	Demo User 2 (teman)	+628111000002	1	2026-11-28 19:43:00.162
305f7224-5a5b-4b04-8922-493c56953cf9	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	Ibu (demo)	+628111000101	2	2026-11-28 19:43:00.163
bbee50d7-ce0b-44cc-a131-943d44fa6106	58b2341b-679c-466e-acee-31d972055e8e	Demo User 1 (teman)	+628111000001	1	2026-11-28 19:43:00.163
1ee1e4fb-f5ef-4f8a-abe5-910c50ff99ad	58b2341b-679c-466e-acee-31d972055e8e	Kakak (demo)	+628111000102	2	2026-11-28 19:43:00.164
e2f8d01b-ee59-4ee0-b29f-4bbfc8058084	21f8f168-6670-400a-bf5a-81fc8bd607e2	Demo User 1 (teman)	+628111000001	1	2026-11-28 19:43:00.165
f54c2fca-80e0-451f-8383-51ace76d4e1b	21f8f168-6670-400a-bf5a-81fc8bd607e2	Ayah (demo)	+628111000103	2	2026-11-28 19:43:00.166
\.


--
-- Data for Name: facility; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.facility (id, name, type, address, phone, latitude, longitude, created_at, updated_at) FROM stdin;
603f2911-954e-430f-a91f-f8ef4ed26a56	Kantor Polisi	POLICE	Jalan Cirendeu Raya	\N	-6.3138640	106.7697590	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
68325f4e-1078-418f-8efb-58d8dca599c5	Kantor Polisi Sektor Cikini	POLICE	Jalan Cikini Raya	\N	-6.1919100	106.8386780	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
065ee3c2-3e39-4b9f-8cd6-9cef62de1628	Kantor Polisi Sektor Kampung Bali	POLICE	Jalan Kampung Bali XXV No 100	\N	-6.1860170	106.8183170	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
099991d0-27ba-47a2-bad2-f3e678915aaf	Kantor Polisi Sektor Metro Tanah Abang	POLICE	Jalan Penjernihan I No 8	\N	-6.2006580	106.8096870	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bf90c6e6-6e29-4b29-9adc-5d4ee0c3a95a	Kantor Polisi Sektoral Pesanggrahan	POLICE	Jalan Bintaro Utara No. 1	\N	-6.2652100	106.7572430	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ab3e24fb-2b50-444f-90a6-3f8dcfc7f72e	Kantor Polisi Sub Sektor Pengumben	POLICE	Jalan Panjang Sukabumi Selatan	\N	-6.2170570	106.7697920	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f134a7b1-e499-488f-8149-340a27933788	Kantor Polisi Sub Sektor Pondok Indah	POLICE	Jalan Metro Pondok Indah	\N	-6.2733550	106.7823620	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
731d2194-1cd9-4f08-abd6-4e6cff45e356	Kantor Polisi Sub. Sektor Gelora	POLICE	Jalan Tentara Pelajar	\N	-6.2095660	106.7967680	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d4cd6ffc-ebe0-4469-9599-7e5bfab9a376	Kantor Polisi Sub. Sektor Menteng Dalam	POLICE	Jalan Rasamala III No.3	\N	-6.2350740	106.8365380	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
72fd8b20-b8f3-4711-a0d7-919e6b521095	Kantor Polisi Subsektor Kebon Baru	POLICE	Jalan Asem Baris Raya	\N	-6.2424630	106.8622530	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
057ef5c0-888f-4f0a-903d-a365e3ec335b	Kantor Polisi SubSektor Tebet Timur	POLICE	Jalan Tebet Raya No. 96	\N	-6.2270940	106.8582010	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c7b6eae9-414a-4df9-8e5a-649940971a70	Kantor Polisi Tamansari	POLICE	\N	\N	-6.1509710	106.8232200	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5fdaa5dc-42b4-4e98-9819-240fdb8a8405	Kantor Polisi Thamrin City	POLICE	Jalan Avenue I	\N	-6.1967130	106.8159880	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
471305aa-5d71-4469-b2f9-4070f4cb37fd	Kantor Polsubsektor Jelambar III	POLICE	Jalan Jelambar Madya	\N	-6.1567640	106.7839480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9eff45d0-b20c-4195-babe-89a65d6a2e2c	Kepolisian Daerah Metro Jaya Direktorat Sabhara Unit Satwa K-9	POLICE	Jalan Ks. Tubun III No 1	\N	-6.1953320	106.8046450	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1592e97a-576d-4545-81b8-fd3e1174fffe	Kepolisian Negara RI	POLICE	Jalan Ks Tubun No.129	\N	-6.1961040	106.8042670	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
55d5f85f-5140-4518-81aa-9b17eee6b825	Kepolisian Negara RI Sektor Pancoran	POLICE	Jalan Buncit Raya Nomor 124	\N	-6.2638770	106.8302220	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7285de32-70c8-49a9-9524-4da735575ae0	Komisi Kepolisisan Nasional	POLICE	Jalan Tirtayasa VII Komplek PTIK Kebayoran Baru	\N	-6.2434900	106.8068050	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
49678b95-98a7-4449-badc-5119b0ffe559	Lantas	POLICE	\N	\N	-6.2247330	106.8279460	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a575f1db-f1ce-4a37-8492-82624a96263c	Mabes Polri	POLICE	\N	\N	-6.2393700	106.8015860	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
570ab6e8-e6fd-4013-beb7-1ec997849911	Markas Besar Kepolisian Negara RI	POLICE	Jalan MT Haryono	\N	-6.2439340	106.8550720	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a04c8324-edfa-4009-a8d1-19ef44adba1f	Markas Besar Kepolisian Republik Indonesia	POLICE	Jalan Trunojoyo	\N	-6.2388330	106.8023930	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e5527f40-9b14-4a19-b9eb-0bef15d0bc17	National Traffic Management Centre POLRI	POLICE	Jalan MT. Haryono	\N	-6.2446390	106.8558320	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
06799fe6-a1af-4e0d-ba3a-cfb66f927884	Pejaten Timur	POLICE	\N	\N	-6.2815810	106.8449450	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
701a4429-6a22-413e-8616-18f227711ee9	Pol Sub Sektor Cempaka Mas	POLICE	Jalan Let Jend Suprapto	\N	-6.1659860	106.8783000	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ad3ec3ec-a0f3-4cfd-8eef-97a75c641af0	POL SUBSEKTOR Cipinang Indah	POLICE	Jalan Cipinang Indah	\N	-6.2374050	106.8928200	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
249beab4-bf31-49e8-a992-91209b7f6ffe	POL SUBSEKTOR Kartini	POLICE	Jalan Laotze Raya	\N	-6.1577790	106.8336550	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0b4d6874-fcd9-4b49-960f-010d4cd6fa0d	Polda Metro Jaya	POLICE	Jalan Jendral Sudirman	\N	-6.2230950	106.8124230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
533808db-0c3c-4630-850f-6db1677abf0b	Police substation	POLICE	\N	\N	-6.1955950	106.8230760	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ba512da4-5c21-45ae-995c-d90107118a1d	Polisi	POLICE	\N	\N	-6.2187900	106.8115650	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b58613e5-af7b-4ec9-b29f-489c048f3e11	Polisi Lalu Lintas	POLICE	\N	\N	-6.1629390	106.8403620	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
52668af2-f2e5-48e4-93cf-89662d3bc6ac	Polisi Sektor Kramat Jati	POLICE	Jalan Merpati	+62 87798145	-6.2901010	106.8690840	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
214eda00-8162-4c52-a97c-c92e679715ee	Polisi Sub Sektor Cipayung	POLICE	Jalan Bambu Apus Raya	\N	-6.3143740	106.8941280	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
fa07daf9-4b29-4e78-bc8f-b80e198cb4ab	Polisi Sub Sektor Jelambar IV	POLICE	Jalan Wijaya	\N	-6.1508320	106.7798330	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
83c33833-18f5-4145-99bc-350be7fa3e33	Polisi Sub Sektor Pesing Wijaya Kusuma	POLICE	Jalan Daan Mogot	\N	-6.1585890	106.7689270	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8d9e00e9-60e7-45fb-aa29-a6bdee9377cb	Polisi Subsektor Cililitan	POLICE	Jl. Cililitan Besar	\N	-6.2635330	106.8661340	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7b9279c2-8cc9-4089-b9fd-8fe8c9ed2ee7	Polisi SubSektor Cipete Selatan	POLICE	Jalan Gaharu I	\N	-6.2792190	106.8069370	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
da16aef4-cae8-4264-9160-8128520d080c	Polisi Subsektor Sunter Jaya	POLICE	Jalan Sunter Kemayoran	\N	-6.1542300	106.8613610	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
73075bc9-d6aa-4e2e-b950-9fe5e448cb34	Polres Jakarta Barat Polsek Kebon Jeruk	POLICE	Jalan Kebon Jeruk Raya	\N	-6.1989740	106.7648960	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
da6e2b9e-bca5-4380-8174-aee510abead4	Polres Metro Jakarta Barat	POLICE	\N	\N	-6.1594760	106.7680210	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
83d0e33d-8aec-4a4d-a47e-dfe08719391a	Polres Metro Jakarta Selatan	POLICE	Jalan Wijaya II	\N	-6.2533750	106.7985690	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cb393cd8-2d93-41b6-b119-abcfb315861a	Polres Metropolitan Jakarta Barat	POLICE	Jalan Letjen S. Parman No.31	\N	-6.1949690	106.7980870	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5b663b6f-1ddd-4edb-9ec3-2b3ffd214be8	Polres Metropolitan Jakarta Selatan	POLICE	Jalan Kyai Maja	\N	-6.2414990	106.7894170	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
35974eda-3cb5-4868-ba77-d36f45fb6362	Polres Metropolitan Jakarta Timur	POLICE	Jalan Matraman Raya No. 224	\N	-6.2145550	106.8629230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7a1350f3-3831-4be4-aca7-d13bbb894268	Polri Resor Pondok Labu	POLICE	Jalan Margasatwa Raya	\N	-6.3125020	106.7955290	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2ce2343e-90bb-4bf9-8d28-52cd0e535025	Polsek Cempaka Putih Barat	POLICE	Jalan Cempaka Putih Barat II Nomer XX	\N	-6.1845920	106.8707080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7a76ba95-b9be-421c-ad45-3eb2f419cec8	Polsek Cempaka Putih Pol Subsektor Rawasari	POLICE	Jalan Percetakan Negara IX	\N	-6.1913950	106.8635760	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8754d220-16bf-4f98-9257-bcef1307c78d	Polsek Cempaka Putih Subsektor Ahmad Yani	POLICE	Jalan Jenderal Ahmad Yani	\N	-6.1835420	106.8752410	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
67834566-0f0e-463e-b6f3-3e7991004333	Polsek Cilandak	POLICE	Jalan Caringin Utara No.1	\N	-6.2832190	106.7931870	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
05746a36-3d5e-4c95-b4e1-79cca271de46	Polsek Cipayung	POLICE	1 Jalan Mabes Hankam	\N	-6.3087480	106.8997900	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
53556dcd-c92f-41fa-839e-a0d1d9d04db9	Polsek Ciputat	POLICE	Jalan Ir. Haji Juanda	\N	-6.3107690	106.7551270	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
88df3d39-d499-473a-938a-f28122683e14	Polsek Ciracas	POLICE	Jalan Raya Bogor	\N	-6.2902550	106.8718130	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
180986aa-9006-4839-affe-f2747644f798	Polsek Jatinegara	POLICE	Jalan Otto Iskandardinata Raya	\N	-6.2437520	106.8682350	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2758bf62-55f7-4bc9-90b9-ee22206ec3e5	Polsek Kebayoran Lama	POLICE	Jalan Ciputat Raya	\N	-6.2498850	106.7783990	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
47fc22b8-3069-4cbb-8829-16ec05077905	Polsek Kebon Jeruk	POLICE	Jalan Kedoya Raya	\N	-6.1678830	106.7631750	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bba54175-acb1-47c6-8039-fc61222a7fdf	Polsek Kemayoran Polres Metro Jakarta Pusat	POLICE	Jalan Landasan Pacu Selatan Ruas A.5 No. 01	\N	-6.1591740	106.8532190	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5a351367-b8a2-4f73-856d-1e13ef4131be	Polsek Makasar	POLICE	Jalan Raya Pondok Gede Jakarta Timur 13560	+622187782579	-6.2911660	106.8845150	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ed5358fd-1b5c-42be-bd77-79f4a444c2e5	Polsek Matraman	POLICE	Jalan Matraman Raya	\N	-6.1993570	106.8544250	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c13044f0-02f8-4b0d-8634-1ad7b90ef064	Polsek Metro Mampang Prapatan	POLICE	Jalan Kapten P Tendean	\N	-6.2406080	106.8266860	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
12e33ec4-007f-4348-89f2-51d05ae34cd1	POLSEK Palmerah	POLICE	Jalan Palmerah Barat III	\N	-6.2073300	106.7895030	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f927b984-e6cb-4a1d-9159-eea937cbb306	Polsek Palmerah Polsektor Kemanggisan	POLICE	Jalan Arjuna Selatan No.21	\N	-6.1840050	106.7920120	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c6b3b431-04a4-4302-a18b-6c321bf574a9	Polsek Pasar Minggu	POLICE	Jalan Raya Ragunan No. 1 Pasar Minggu	\N	-6.2857920	106.8420920	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
adfda811-8080-46bd-bbff-ddb528643943	Polsek Pulo Gadung	POLICE	Jalan Bekasi Timur	\N	-6.2103310	106.8909170	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0164a0f6-6755-4675-b17d-eb44d9113931	Polsek Tamansari	POLICE	\N	\N	-6.1596300	106.8187660	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f252ee28-e83c-41fa-b9bd-27fb572a36f6	Polsek Tambora Pol Sub Ketapang	POLICE	Jalan Hanura Nomer 1	\N	-6.1604040	106.8126910	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ee79c593-6036-4e5d-a8cb-0706a1c9d0b1	Polsek Tanjung Duren	POLICE	Jalan Tanjung Duren Raya	\N	-6.1739920	106.7893600	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
be3aa110-1a57-4442-97ce-079842c5688b	POLSUB Sektor Bendungan Jago	POLICE	Jalan Bendungan Jago No.12	\N	-6.1595770	106.8551350	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4b72261b-099c-43ea-9c8a-9a80ad603e91	Polsub Sektor Karang Tengah	POLICE	Jalan Bona Indah Raya I	\N	-6.3006250	106.7821980	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6ab9b372-4ccc-4216-a994-1100be0b7a3c	Polsub Sektor Kebon Sereh	POLICE	Jalan Jend. Ahmad Yani	\N	-6.2041720	106.8732410	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f1cca41b-cf09-4e89-8529-a5db0f697b64	Polsub Sektor Kota Baru	POLICE	Jalan Angkasa	\N	-6.1571080	106.8453540	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b39802c6-6c3c-4263-a625-080c66e1ccbf	Polsub Sektor Tomang	POLICE	Jalan Kyai Tapa	\N	-6.1665770	106.7985090	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
86eda2ed-3437-47b2-bb95-928361c7991a	Polsubsektor Citraland	POLICE	Jalan Letjen S Parman	\N	-6.1673910	106.7874890	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
545db1cd-3f26-47fb-87cb-2a2bce607ce4	PolSubsektor Gedong Sektor Pasar Rebo	POLICE	Jalan Trikora Raya	\N	-6.3051740	106.8653080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
be68969a-6030-4580-b9ea-7d9a89b59eab	Polsubsektor Permata Hijau	POLICE	Jalan Biduri Blok I	\N	-6.2151080	106.7798410	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8bf5e03d-2721-4199-b3ba-d7034b97f151	Polsubsektor Petojo	POLICE	\N	\N	-6.1650790	106.8130950	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
298d9a3c-cb3a-40a4-89f8-fb932c457092	Pos Polisi Bandara	POLICE	Jl. Bandara Halim	\N	-6.2632500	106.8866680	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
096c80f6-5319-442b-b508-6fa0d19b3fbd	Pos Polisi Blok M	POLICE	\N	\N	-6.2438590	106.7993740	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3fb9a68a-e4fa-4b8f-b846-d20a2d743658	Pos Polisi Bukit Duri	POLICE	JALAN BUKITDURI PANGKALAN	\N	-6.2167270	106.8628060	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d4432be0-6e00-4e24-a6f0-5f38197cb49c	Pos Satpam	POLICE	\N	\N	-6.2855360	106.8326480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
16dea182-5868-4999-842d-65de34808df7	Sekolah Polisi Wanita	POLICE	\N	\N	-6.2877640	106.7689910	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
097fbd39-bdac-40cb-aeca-973568fc0f59	Bidakara Medical Center	HOSPITAL	Jalan Tabanas	\N	-6.2401610	106.8411680	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ac91ffe6-68f8-48d5-81a0-18cc6167489b	Dentalogic Fatmawati	HOSPITAL	32 Ruko Soho Botany Hills, Cilandak, Jakarta Selatan, 12430	\N	-6.2998300	106.7959610	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f81900d5-8640-453f-ab1c-1691f93ee39a	Dentista	HOSPITAL	8A Jalan Sebret, DKI Jakarta, 12550	\N	-6.2854950	106.8335560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f82448ab-4fee-4399-863c-28b6f162092e	Dermaster Pakubuwono	HOSPITAL	Jalan Kyai Maja, South Jakarta, 12130	\N	-6.2406030	106.7879190	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
397c7fd4-59bd-4b6e-a798-39d71d0d36a6	Emergency	HOSPITAL	25 Jalan Budi Kemuliaan, 10110	+62213501012	-6.1804350	106.8181300	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e65ba1ae-2bdf-48c9-b1af-3686b66a4b9b	Garuda Sentra Medika	HOSPITAL	Blok B15 Kav 1 Jalan Angkasa Raya, Kemayoran, Jakarta Pusat, 10610	+622142883359	-6.1572890	106.8414240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
949f9602-b4fb-4e10-ae05-d68664a44506	Gedung A & B Rumah Sakit Pusat Otak Nasional Prof. Dr. dr. Mahar Mardjono Jakarta	HOSPITAL	Jalan MT Haryono	\N	-6.2466360	106.8704210	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
706c463e-d63f-42da-8855-53806299b9a4	Gedung Anggrek	HOSPITAL	Jalan Persahabatan No.1	\N	-6.2029110	106.8849850	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
88442df4-8328-4182-9846-d456cf2e6c93	Kartini Hospital	HOSPITAL	Jalan Ciledug Raya No. 94-96, Cipulir, Kebayoran Lama, RT.10, RT.13/RW.6, Cipulir, Kebayoran Lama, South Jakarta City, Jakarta 12230	\N	-6.2383430	106.7697760	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c350e397-9f7a-4b8d-83b7-356355daa9dc	Klinik Mata Nusantara	HOSPITAL	Jalan TB Simatupang	\N	-6.2917120	106.7825280	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
806d9518-0422-4ebc-91e3-40fe1c434ca1	Klinik SouthernUK	HOSPITAL	22 Jalan Kelapa Tunggal, DKI Jakarta, 13120	\N	-6.2078760	106.8675390	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c002c142-31fc-4886-b982-9b639247f87d	Klinik Utama Airlangga	HOSPITAL	26 Jalan Raya Tengah, Pasar Rebo, Jakarta Timur, 13760	\N	-6.3016430	106.8590620	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f472c53f-3535-4f18-9254-cbe810423b7e	Lamina Hospital	HOSPITAL	\N	\N	-6.2843240	106.8270480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3d8bbec6-946e-4cef-a2d1-1ff246bf722a	Mayapada Hospital	HOSPITAL	\N	\N	-6.2981070	106.7859830	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1d9d907a-0dc2-4800-a706-144f8ef79693	MELANGE KOREA Aesthetic Clinic	HOSPITAL	Jalan Podomoro Avenue, Tanjung Duren Selatan, Tanjung Duren Selatan, West Jakarta, 11470	+62 21 50207246	-6.1772920	106.7895940	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0317d50f-ccb2-44f1-b57d-70bcded2974d	Ocean Dental Tebet	HOSPITAL	57 Jalan Tebet Raya, Tebet, South Jakarta, 12820	\N	-6.2282880	106.8554620	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
82e34f22-db64-485c-bed5-6cd95eab8a8f	Plong Cireundeu Totok Punggung	HOSPITAL	1 Jalan Cirendeu Raya, Kecamatan Cilandak, Tangerang Selatan, 15419	\N	-6.3045440	106.7738690	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
12c0e5c1-fad4-4cda-98d6-21c4dafbe7fc	Plong Kramat Jati	HOSPITAL	23 Jalan Raya Inpres, Kramat Jati, Jakarta Timur	\N	-6.2889940	106.8693590	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
229b41c3-345e-4e94-97b7-cd439adc63f3	Primaya Evasari Hospital	HOSPITAL	Jalan Rawamangun No 47 Pramuka Jakarta Pusat	\N	-6.1935520	106.8597560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
874a3f6e-389b-4567-b240-6093f127bf1d	Puskesmas Kecamatan Pesanggrahan	HOSPITAL	RT.001/008 No.1 Jalan Palem VIII, DKI Jakarta	\N	-6.2237470	106.7599890	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cf87c8bc-4e1d-4030-a20b-329b74117198	Puskesmas Kecamatan Senen Kramat Baru	HOSPITAL	4B Jalan Kramat Baru, Kramat, 10450	\N	-6.1823340	106.8442280	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
fcefa327-2350-4385-a884-9597a6c4d336	RS Abdi Waluyo Physiotherapy	HOSPITAL	\N	\N	-6.1889140	106.8285950	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ca622e81-bcf4-48f9-8cca-f71bc834cb8f	RS ADHYAKSA	HOSPITAL	\N	\N	-6.3078320	106.8927310	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ab2e614c-ddb0-4d2e-aa65-d132e3a9e560	RS AGUNG	HOSPITAL	\N	\N	-6.2091790	106.8463580	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8e8402d5-68c9-47fd-bf1e-6aed70be67c6	RS ANGGREK MAS	HOSPITAL	\N	\N	-6.2030310	106.7726840	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9ddd8a55-4f39-4380-9764-7f52cad549d0	RS Angkatan Udara Dr. Esnawan Antariksa	HOSPITAL	Jalan Merpati Nomor 2 Halim Perdanakusuma Jakarta 13610	\N	-6.2574870	106.8921950	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2fb012a4-fb5b-4a43-afa9-fcfe22b06a3f	RS Bhakti Mulia	HOSPITAL	Jalan Aipda Ks Tubun No.32	\N	-6.1995790	106.8006180	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d197228f-fa59-4d13-9481-56707e2a62f8	RS BHAYANGKARA RADEN SAID SUKANTO	HOSPITAL	\N	\N	-6.2696090	106.8711150	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ac92fabc-918e-45b5-bb80-8fb477abd706	RS BRAWIJAYA SAHARJO	HOSPITAL	\N	\N	-6.2245700	106.8480330	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c0bbfe13-249b-42cf-ad73-ff8c58e79f82	RS DHARMA NUGRAHA	HOSPITAL	\N	\N	-6.1960080	106.8863980	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2953baf6-18b1-494c-8c41-3c682b9b0ad7	RS DR. SUTOYO PUSREHAB KEMHAN	HOSPITAL	\N	\N	-6.2674000	106.7666230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4a41a534-878c-44ab-97d0-ee3cd268721a	RS EMC PULOMAS	HOSPITAL	\N	\N	-6.1802380	106.8837430	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
54f433c4-b7a5-43e4-8323-c1fe9bc51eee	RS GANDARIA	HOSPITAL	\N	\N	-6.2439270	106.7907440	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2c4756ad-0454-4bfb-a16b-ae159ecae9eb	RS Grha Kedoya	HOSPITAL	Jalan Arteri Panjang 26	\N	-6.1681270	106.7648570	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
053d6184-4b37-48b1-849b-fe2b6f19fb5f	RS Haji	HOSPITAL	Jalan Raya Pondok Gede	\N	-6.2898380	106.8891750	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
11934ee7-9e4c-4ab1-b906-5ceeb8f299f1	RS HARAPAN BUNDA	HOSPITAL	\N	\N	-6.3029510	106.8680210	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6a0544a4-02c8-4f7d-a608-05c23eeaee02	RS HARAPAN KARTINI	HOSPITAL	\N	\N	-6.2861000	106.8159370	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4ba2192b-b50a-4ae3-9408-f4a2750863de	RS Hermina Jatinegara	HOSPITAL	Jalan Jatinegara Barat No. 126	\N	-6.2212370	106.8647140	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1600066b-7381-4ee5-93bc-b5fb17492889	RS HERMINA KEMAYORAN	HOSPITAL	\N	\N	-6.1542240	106.8456840	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e9d98e6e-ceba-4276-a1c7-005a15b03267	RS ISLAM JAKARTA CEMPAKA PUTIH	HOSPITAL	\N	\N	-6.1706550	106.8708220	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e88abe5c-95ae-4073-9d2a-6157fde10687	RS JAKARTA MEDICAL CENTER	HOSPITAL	\N	\N	-6.2713210	106.8302100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
23bc734c-efcf-4745-abef-fdd34b66498a	RS Jantung Jakarta	HOSPITAL	Jalan Matraman Raya No. 23, Jakarta Timur, Jakarta	\N	-6.2001800	106.8553880	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a55fb064-5a80-449a-a4fa-94229af3b216	RS K	HOSPITAL	\N	\N	-6.2020350	106.8468710	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
73fb67b8-627f-418f-b62c-d14e234322fd	RS KESDAM JAYA CIJANTUNG	HOSPITAL	\N	\N	-6.3073690	106.8589440	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
43cb7703-a03d-42d8-99fe-cf9041198b8f	RS Khusus THT- Bedah Ciranjang	HOSPITAL	Jalan Ciranjang	\N	-6.2367120	106.8113070	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
723b3509-8ce3-4db8-9818-8906887c4c08	RS KRAMAT 128	HOSPITAL	\N	\N	-6.1856110	106.8439660	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
21ba8047-ff42-4f48-9bb0-fa42164dc82e	RS MANUELA	HOSPITAL	\N	\N	-6.1504410	106.8259410	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f6ec459f-ad6d-47c8-986f-e3c84f055396	RS MARINIR CILANDAK	HOSPITAL	\N	\N	-6.3048410	106.8106180	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
087a3e2e-117a-455f-bead-04b8739c1ad8	RS MEDIKA PERMATA HIJAU	HOSPITAL	\N	\N	-6.2181710	106.7780250	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f54f4a72-fe7a-49a8-abc5-de3397326454	RS MEDISTRA	HOSPITAL	\N	\N	-6.2398350	106.8336600	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5ada2df7-5e4b-4b03-ac5d-083c2029b578	RS MITRA KELUARGA KELAPA GADING	HOSPITAL	\N	\N	-6.1518140	106.8970400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b9244c2b-6171-4988-9ed3-8c41f56e4511	RS MITRA KELUARGA KEMAYORAN	HOSPITAL	\N	\N	-6.1521120	106.8585960	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6d76e222-64fd-4a3d-81e6-e0dcff1e4e75	RS Muhammadiyah Taman Puring	HOSPITAL	Jalan Gandaria 1 No.1, RT.7/RW.2, Kramat Pela, Kec. Kby. Baru, Kota Jakarta Selatan, Daerah Khusus Ibukota Jakarta 12130	\N	-6.2415670	106.7871600	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7507d747-c939-483b-b14d-83c3dca1e7d0	RS Patria IKKT	HOSPITAL	Jalan Cendrawasih No.1 RT/RW 05/01	\N	-6.1973050	106.7926200	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ff54fe18-2841-49e4-8b1d-1272e5f40385	RS Pertamina Tanjung Duren	HOSPITAL	Jalan Tanjung Duren Dalam III	\N	-6.1828980	106.7907690	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dc213692-904b-4929-9d88-05f26c140f7e	RS Petukangan	HOSPITAL	\N	\N	-6.2368520	106.7517240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2ddb026c-4495-4025-988e-6b389a59bf09	RS PONDOK INDAH	HOSPITAL	\N	\N	-6.2838410	106.7815930	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
98913c6f-aaf2-41dd-9d9c-0b43948cc111	RS Premier Jatinegara	HOSPITAL	Jalan Jatinegara Timur	\N	-6.2216910	106.8688370	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b5e9a218-6224-4d65-9633-c6b1075e17ae	RS Prikasih	HOSPITAL	\N	\N	-6.3144210	106.7941710	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9aeaf93d-a8cf-400e-837a-bf50d4cafc2e	RS PUSDIKKES	HOSPITAL	\N	\N	-6.2768160	106.8694700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
29766b97-53e6-45b7-8f1f-cfcf1b8e70d6	RS Sanatorium Dharmawangsa	HOSPITAL	Jalan Dharmawangsa Raya No. 13	\N	-6.2550320	106.8028010	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e52b69c8-aaa5-4021-a5aa-c41623b5ef89	RS SETIA MITRA	HOSPITAL	\N	\N	-6.2812580	106.7958230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
aabddbe3-2523-4143-8cf3-b8ab2e2c0206	RS Siaga Raya	HOSPITAL	Jalan Siaga Raya	\N	-6.2729040	106.8390950	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
55d27769-4bbe-4fc3-860f-c8987c0f7fc1	RS SILOAM ASRI	HOSPITAL	\N	\N	-6.2545420	106.8323330	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
af462aca-449f-453e-b5ef-e16eff7e1366	RS SILOAM KEBON JERUK	HOSPITAL	\N	\N	-6.1908390	106.7637230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dff6d6da-f7f3-4a12-afe9-c7b6eb13938d	RS SILOAM TB SIMATUPANG	HOSPITAL	\N	\N	-6.2922460	106.7843720	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ab9fb298-48ad-4983-8435-596fbe421e51	RS TEBET	HOSPITAL	\N	\N	-6.2427410	106.8501650	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
397f91d6-6a1b-4174-b844-83181db780f5	RS TRIA DIPA	HOSPITAL	\N	\N	-6.2508860	106.8419480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1b107455-d854-4a8f-8bb7-236c11b5715b	RS Ukrida Duri Kepa	HOSPITAL	\N	\N	-6.1851700	106.7808060	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
777b39d3-5878-40d2-9599-c063e05484cc	RS YARSI JAKARTA	HOSPITAL	\N	\N	-6.1698400	106.8690490	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c64b9b7a-95ce-48af-b729-66378ebca080	RSIA Kemang	HOSPITAL	Jalan Ampera Raya	\N	-6.2861610	106.8192960	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
152e120b-8c50-48c9-9597-b553f0565eec	RSU ROYAL TARUMA	HOSPITAL	\N	\N	-6.1665350	106.7852310	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7a335632-33c1-470e-bba0-71ebff8bbef0	RSU SUMBER WARAS	HOSPITAL	\N	\N	-6.1686620	106.7976260	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
140a04fd-34d0-42e7-bb33-f5a8c29a9a84	RSUD JAGAKARSA	HOSPITAL	\N	\N	-6.3161760	106.8113630	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8bdff99f-598f-44c1-8e92-e7c51fad9062	RSUD Kecamatan Kemayoran	HOSPITAL	Jalan Serdang Baru No.1	\N	-6.1566770	106.8637810	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d0c63a8b-ccbd-42b1-9825-a2c0de183d12	Rumah Sakit Ibu dan Anak Aries	HOSPITAL	Jalan Tanah Sereal VII	\N	-6.1576320	106.8099990	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
febe00ee-2cd7-4ead-9578-405a18f72221	Rumah Sakit Ibu dan Anak Ibnu Sina	HOSPITAL	\N	\N	-6.1604030	106.7960690	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
41734f12-5595-4508-b433-d3b041bf44c1	Rumah Sakit Jiwa Dr Soeharto Heerdjan	HOSPITAL	Jalan Prof Dr Latumenten	\N	-6.1628450	106.7885060	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
fce86a3a-b6f2-47f0-9bb4-47f6a76e998f	Rumah Sakit Pelita Harapan	HOSPITAL	\N	\N	-6.1698220	106.7837100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2b2f78b1-ceb8-481e-94d7-873ed99714f0	Rumah Sakit Sumber Waras	HOSPITAL	Jalan Kyai Tapa No. 1, Grogol	\N	-6.1678720	106.7979850	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
09e95e43-e15f-4b04-9664-3ff4d3abe6ef	Afiat Medical Center	CLINIC	Jalan Dukuh V No 100	\N	-6.2936600	106.8785410	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
17010d06-b5d2-4575-add3-56ad9fc12aaf	Al Ikhlas Medical Center	CLINIC	\N	\N	-6.2789230	106.7999490	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b161902c-5784-4f1d-b35d-e60af2850181	ALC Medical Clinic	CLINIC	\N	\N	-6.2364390	106.7977810	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ac95c34a-ead1-4cb0-b4b1-862bd10f6631	An-Nur Medical Centre	CLINIC	Jl. K.H. Abdullag Syafe'i No.12, Tebet	\N	-6.2256150	106.8561050	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e13d187f-ee5c-4fed-a3e6-1da49535c750	Apotek dan Klinik KK	CLINIC	431A Jalan Tanjung Duren Timur VI, Grogol Petamburan, Jakarta Barat, 11470	\N	-6.1823370	106.7837550	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1584790b-ec73-4e5e-9a22-85dfbf5aa8ce	Apotek Sultan	CLINIC	13740	\N	-6.3179720	106.8783480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a0573e07-01d8-4481-a43f-a4b388ec5bbf	Assadah Medical Center	CLINIC	\N	\N	-6.2332770	106.8567240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d9a33a9f-c4f5-453d-a755-fe81075521ef	Azzahra Medical Centre	CLINIC	Jalan Dewi Sartika No 352, Cawang, Kramatjati	\N	-6.2471880	106.8674940	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
19127d1c-1092-41ac-9988-a6e8ba0f1a55	Bakthir Medical Centre	CLINIC	DKI Jakarta	\N	-6.2671940	106.8604780	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
06f648aa-0084-4f1b-b8b5-4661b8129610	Balai Kesehatan Masyarakat TNI AL Pangkalan Jati	CLINIC	Komplek Hankam	\N	-6.3130370	106.7838330	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
215b1ddb-3fc7-4e3b-aba4-3aa05aa1dc5c	Balai Pengobatan	CLINIC	\N	\N	-6.2991090	106.8399760	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7756dce0-f79c-478b-84bb-7214f66818db	Balai Pengobatan Umum Bina Publik	CLINIC	Jalan Pete IV	\N	-6.2560870	106.7947180	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6a4492f8-56e3-421a-a87a-4e31f51d1f5b	Balai Pengobatan Umum Yayasan Al-Fatah Berdikari	CLINIC	Jalan Tanah Merdeka X RT 07 RW 06 Rambutan, Ciracas, Jakarta Timur	\N	-6.3150160	106.8805940	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e1a48717-f2a5-4d2f-ba44-01a21ba95c82	Balkesmas STIK-PTIK	CLINIC	Jalan Tirtayasa VII	\N	-6.2436060	106.8071800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1268a7e6-fb0f-4be7-830e-53c49d1f8e0b	Berkah	CLINIC	\N	+622156943838	-6.1548550	106.7881240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
26259f0b-1f94-4126-91ae-489516efab6c	Bhakti Medika Sejahtera	CLINIC	\N	\N	-6.1922300	106.8548850	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cdb77b0f-39e3-46df-bd4d-d8c4d88785af	Bidan Laurenza	CLINIC	\N	\N	-6.2422050	106.8954480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
52edd31b-f4ae-40b1-93fd-fc2d4a9e356b	Bidan Lenti	CLINIC	\N	\N	-6.2504950	106.8707080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
fb360287-206a-4719-a9bf-e57136572abb	Bidan Lina	CLINIC	\N	\N	-6.2408140	106.8893730	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9616a9cb-88dc-4cd7-b112-39e3cf00e3de	Bidan Neni	CLINIC	\N	\N	-6.2410750	106.8925090	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
611e8ea8-b726-4f64-8ff2-8868e044320e	Bio Medika	CLINIC	Jalan Gandaria I	\N	-6.2494180	106.7913140	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
eb908e47-5a57-4a6b-b1df-d4affa0e0b61	Biomedica	CLINIC	\N	\N	-6.1892290	106.7703960	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b0ee02ed-e086-48b1-bb4f-e93a71a171c7	Carla Skin Clinic	CLINIC	Ruko Inkopal Kelapa Gading	\N	-6.1538410	106.8933290	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2f83aa77-a01b-4ced-b1c5-241720d559b3	Cendana	CLINIC	26B Jalan Jelambar Baru Raya, DKI Jakarta	+62215643067	-6.1550080	106.7919190	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0613e6ca-bcbe-4953-b97c-d4417576ca71	CHC Clinic	CLINIC	No.17 - 19, RT.15/RW.7 MNC Tower, Jl. Kebon Sirih, Central Jakarta, 11840	\N	-6.1846310	106.8317070	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6d19c6f0-5f96-444c-b6fd-96a6a691bfc1	Ciputra Medical Center	CLINIC	\N	\N	-6.2244960	106.8238430	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c6db3e22-e3e6-4770-84ae-8af4a4fa65c0	Cito Laboratorium	CLINIC	4 Jalan Cendrawasih	\N	-6.2564780	106.7780050	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ac49f132-21d0-458b-b6cd-8b7d9b92b512	Citra	CLINIC	\N	+622156888464	-6.1880480	106.8068020	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
29202bc7-0005-404e-9339-1fde0ba25953	Clinic Diagnostic Naratama	CLINIC	\N	\N	-6.2996840	106.8398580	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
38c7454e-1aef-4c59-9d8f-71e5cfa072b7	Dinas Kesehatan Lantamal III Balai Pengobatan Gandaria	CLINIC	Jalan KRI Ajak	\N	-6.2548580	106.7923150	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e46f9647-58b0-4004-a517-da2da9be4321	Dinas Penerangan TNI AD Medical Center Kartika	CLINIC	Jalan Abdulrahman Saleh I No. 48	\N	-6.1781620	106.8388120	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1d0c4a8e-88fc-4ccf-a4be-8e130a3bfaeb	E-Labs Telkomedia	CLINIC	Jalan Perikanan No,17A, DKI Jakarta	\N	-6.1914090	106.8553380	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cf1a1de7-f600-4aa3-835e-4ded71d6c406	Erha Clinic Kemanggisan	CLINIC	No.50 Jalan Kemanggisan Utama Raya, Palmerah, West Jakarta, 11420	\N	-6.1899230	106.7909880	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
57b12eec-7ece-4e27-bc1d-0086a94ee428	Essenskin Dermatovenereology	CLINIC	\N	\N	-6.2776870	106.8044740	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
843108e9-99f8-44c2-8e67-f47f4598ad3a	FLTP BPJS Bakti Timah	CLINIC	\N	\N	-6.1916910	106.8057120	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7b6bd09b-df3a-4ec5-adf7-49f5ad17929f	Gedung Medical Center	CLINIC	DKI Jakarta	\N	-6.2921920	106.7732090	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
fd282d3d-50e8-4ae1-b92c-f563bc81b238	Graha Tirta	CLINIC	\N	\N	-6.1738730	106.8208890	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5aad8253-76a6-4ae1-988b-fa7a1cd7498b	Imanuel	CLINIC	\N	\N	-6.1550600	106.7909320	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
71dedba5-0861-4d44-bcc8-6ea54b674fac	Immanuel	CLINIC	\N	\N	-6.1602330	106.8176190	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
74760346-b54b-4273-84ee-d83c42284c9f	Jakarta Derma Clinic	CLINIC	Jalan Boulevard Raya 12	+62 21 2957 8538	-6.1716570	106.8987030	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0140194c-ae7e-4c95-8ad0-8c022c60163c	Jakarta Skin Center	CLINIC	Jalan Radio Dalam Raya	\N	-6.2529470	106.7909420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c4d1d374-55d9-4daa-aacb-9302efb0f1e0	Kemayoran	CLINIC	\N	+622122420342	-6.1626840	106.8430270	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a9f53920-9aee-4ddf-9b28-aba5ab351187	Kinara Klinik	CLINIC	Jalan Kali Baru Timur III	\N	-6.1716640	106.8502020	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f1e6a7fe-93a8-41fa-8f39-199dcdf01c81	Klinik Aditya	CLINIC	Jalan Adityawarman I	\N	-6.2427040	106.8031570	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8d5d9517-5a48-488b-8287-1567b3d3d576	Klinik Afiyah	CLINIC	\N	\N	-6.2722100	106.7515870	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c412f6e3-42bc-4ecc-8cc0-ec13f556d014	Klinik Aji Waras	CLINIC	Jalan Cilandak KKo	\N	-6.2977250	106.8154680	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1e4db88c-cc40-4923-8fd7-81beca95c2d1	Klinik Amanda	CLINIC	Jalan Srengseng Raya	\N	-6.2087740	106.7587240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d83ae5f7-ca6f-477a-aef6-e9b0c2a1da27	Klinik Anggrek	CLINIC	Jalan Kerajinan I Dalam	\N	-6.1542810	106.8136790	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
94c03ba0-4e82-404c-8c12-6fc5b79502b0	Klinik Asri Husada	CLINIC	DKI Jakarta	\N	-6.2929730	106.8716980	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ee510988-e316-46ab-ab34-3df831b10287	Klinik Athifa	CLINIC	DKI Jakarta	\N	-6.2795990	106.8348670	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c6d01936-e709-40be-b58b-62932b8b13a8	Klinik Bersalin	CLINIC	\N	\N	-6.2167010	106.8551300	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dec02bf7-4b0b-4426-aa4a-7d8541b326d0	Klinik Bima Sakti	CLINIC	DKI Jakarta	\N	-6.2710440	106.8445110	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7b350220-65d9-483c-b825-bf9fba93ddea	Klinik Bintaro Asri	CLINIC	Jalan V.C Veteran Raya	\N	-6.2775330	106.7619460	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
864171cb-eb29-4739-b4b1-7b24a4eb998d	Klinik Bio Life	CLINIC	Jalan Raya Pos Pengumben	\N	-6.2171090	106.7616480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b0624a34-2188-416d-813c-7c6d76ad933d	Klinik Budhi Pratama	CLINIC	Jalan Raya tengah No.26	\N	-6.3014630	106.8590420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
675fb6f1-71c6-44b5-b9a2-fbfeba3afa95	Klinik Cempaka	CLINIC	Jalan Sunter Kemayoran No. 6	\N	-6.1555870	106.8638410	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
055f812d-5ee2-4db6-ab5c-c261887c7ba1	Klinik Cendana	CLINIC	Jalan Tavip IX Nomer 10	\N	-6.1580570	106.8092560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d8f5b2e9-6cf0-4dcb-a75f-4dfa319329ee	Klinik Cikajang	CLINIC	Jalan Cikajang	\N	-6.2393860	106.8107720	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6b990d32-e1d3-4494-926c-f0f28b578ad7	Klinik Cipete	CLINIC	Jalan Cipete Raya	\N	-6.2777430	106.8037860	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
47aed5f7-bade-4de1-869f-91106e77707b	Klinik Cipinang	CLINIC	Jalan Raya Bekasi Timur No. 206	\N	-6.2104930	106.8924160	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dd00f13b-cb4e-4a9d-a954-48f32b3b64a0	Klinik Cipta	CLINIC	\N	\N	-6.1552910	106.7683310	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
32b7ec1e-4846-4d49-87d1-aaf56d3db3b6	Klinik Citra	CLINIC	Jalan Kebayoran Lama No 33	\N	-6.2133290	106.7787590	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7be58339-ccc6-4270-ad59-2891a8ac4e36	Klinik Citra Medika	CLINIC	Jalan KH. Mas Mansyur	+622182562485	-6.1943040	106.8142450	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ccd8fa37-4ffe-4456-8c0c-75d4f343a3c1	Klinik Daar Shifa	CLINIC	Jalan KH. Mas Mansyur No.47	\N	-6.1954610	106.8148420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e7306d75-a79d-4c4f-95a8-a763e85b76d3	Klinik dan Lab Biomedica	CLINIC	\N	\N	-6.1652910	106.7624390	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
fa8ece57-733e-46b1-9060-c430c8148696	Klinik dan Laboratorium Biotest	CLINIC	\N	\N	-6.2443350	106.8097700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4eadb8ad-bfce-47f2-ac4c-38eefd1d84ce	Klinik dan Rumah Bersalin Tjakra	CLINIC	Jalan Masjid Al-Ishlah	\N	-6.3198510	106.8657940	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b298a245-5f02-4ee5-a7f9-665df992af40	Klinik Denta Medika	CLINIC	DKI Jakarta	+62217973710	-6.2527730	106.8429430	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3f33b6d9-7b1d-4974-bdc8-7db73c620bc1	Klinik Dermaglam	CLINIC	Taman Alfa Indah Joglo	\N	-6.2230450	106.7552650	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b6f1f5ab-0ad8-4a4d-97f8-ce69392dbee9	Klinik dermaster Crystal	CLINIC	\N	\N	-6.2022110	106.8241220	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ace36e86-7d6b-4d73-ba5a-9109c877b28b	Klinik Dharma Bhakti Medika	CLINIC	Jalan Cireundeu Raya	\N	-6.3123580	106.7705280	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
790c9533-932a-438d-89ef-ad0f1ffefc7d	Klinik Dhil Medika	CLINIC	Jalan Taman Sunter Indah	\N	-6.1511990	106.8760290	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
200da316-71b7-459d-b063-981a64bc3ff1	Klinik Diasozo	CLINIC	Jalan Praja III	\N	-6.2508170	106.7794380	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
48b4a309-1355-4aad-af60-0edd952853ba	Klinik Dokter Keluarga	CLINIC	Jalan Centex	\N	-6.3186600	106.8776420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
69439d19-6385-4f27-b909-b193e72a8f7a	Klinik Dokter Kita	CLINIC	Jalan Cilandak KKo No. 1A Ragunan	\N	-6.3077150	106.8140330	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5a8d5042-4433-48b0-9e2a-25b47c5c5522	Klinik Dokter Pili	CLINIC	Jalan Praja Dalam E	\N	-6.2531340	106.7834230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ecca0f2c-12c0-40fe-8fa2-23dcbf63fe53	Klinik Dr. Mekka	CLINIC	Jalan Kali Baru Timur III No.110	\N	-6.1720400	106.8514560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e127ab37-7c3d-4de5-ac79-bd843b81a2d6	Klinik Elyna	CLINIC	Jalan Jati	\N	-6.3117160	106.8612860	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a9aad82c-0565-464b-9898-4cb0e5d90afb	Klinik Fakhira	CLINIC	Jalan Masjid Al Barkah No. 34	\N	-6.2210880	106.8495250	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9cf288f4-1a92-475a-8a99-acffa8ae33a2	Klinik Familia	CLINIC	Jalan Tanah Sereal XIII Nomer 11A	\N	-6.1549900	106.8090230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3281a089-4fbf-45d8-82bb-efbd8582a3c8	Klinik Firdausy	CLINIC	\N	\N	-6.2165560	106.8555470	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3cf9f070-43be-441a-86e0-06fbd823b42d	Klinik Gigi dan Apotek Tumbur	CLINIC	Jalan Pahlawan Raya	\N	-6.2973200	106.7611750	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d5d4ac7d-31c3-48ec-a318-bb3e9dc011e2	Klinik Graha Medika	CLINIC	Jalan Z No 60	\N	-6.2188630	106.7701730	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
55914a6b-fb0d-42d9-ab48-49c250231f2f	Klinik Herbal Bahasa Alam	CLINIC	Komplek Pelita Air Service No 1	\N	-6.2762830	106.8676330	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e170acce-cd91-4c20-bf50-bab378b8881e	Klinik Hong Natura Medika	CLINIC	451A Jalan Tanjung Duren Utara IV, Grogol Petamburan, Jakarta Barat, 11470	+622123097090	-6.1719400	106.7828490	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
62b2111d-ede3-44d0-9a86-c564e4ff1086	Klinik Husada Mulia	CLINIC	\N	\N	-6.1548080	106.7981170	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
420aa31a-47ad-4b8e-b4d4-ada9ed9fbaad	Klinik Iltizaam	CLINIC	Jalan Amil Raya	\N	-6.2740000	106.8341300	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c7c35ce7-67e7-4eb2-8dfc-cbcc7e8dbfe0	Klinik Kedoya	CLINIC	Jalan Kedoya Raya B4	\N	-6.1615730	106.7670040	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
14cf42b0-3567-4a2e-be57-9b61884df3e6	Klinik Lotus	CLINIC	Jalan K.H Moh. Mansyur Nomer 126D	\N	-6.1576100	106.8084110	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f50bea96-a41c-4fa2-b53a-31ce323b4f9c	Klinik Makmur Jaya	CLINIC	Jalan Wr Supratman	\N	-6.3044420	106.7567370	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b263d83e-17d1-4422-9903-d3b2a56cb254	Klinik Mata JEC @Tambora	CLINIC	\N	+622129221000	-6.1625630	106.8079830	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
51e32985-a64d-4cd1-815d-97b3ccee59bf	Klinik Medikatama	CLINIC	Jalan Cireundeu Raya	\N	-6.3066820	106.7724150	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
71121189-1ec6-42af-b242-67588bb79f25	Klinik MH. Thamrin	CLINIC	Jalan	\N	-6.1621630	106.8544080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
79bba1b7-ee6f-4d9d-ab3e-436fa3a22de0	Klinik Mutiara Hati	CLINIC	Jalan Sumur Batu	\N	-6.1661650	106.8670080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dab6d074-5d91-4dc7-8935-6b234d40501c	Klinik Pondok Karya	CLINIC	Jalan Komplek Polri Pondok Karya	\N	-6.2422200	106.8218940	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
74d8b49d-227d-4db4-862b-77de8a059d82	Klinik pratama Aisyah	CLINIC	Jalan Kebahagiaan No.9	\N	-6.1546040	106.8168700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4e45a211-341f-4b9c-bdf5-e035754daeb4	Klinik Pratama Paskalis	CLINIC	Jalan Ranjau	\N	-6.1613780	106.8723930	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4f957449-11d4-49ae-882d-b2a643f2941f	Klinik Pratama Sunter Medical Center	CLINIC	Jalan Sunter Kemayoran	\N	-6.1570480	106.8666760	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ceb2d2a0-4905-408c-8f4d-e30c3c3c31ec	Klinik Taman Kota	CLINIC	Jalan Taman Kota	\N	-6.1594740	106.7570240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9dce197b-7c18-4068-9329-68d5bead121f	Posyandu Ade Irma Suryani	CLINIC	DKI Jakarta	\N	-6.1562140	106.8673610	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5c58b4be-90c7-480d-9f1a-32f694e4a2fb	Dinas Kebakaran DKI Jakarta	FIRE_STATION	Jalan Raya Tanjung Barat	\N	-6.2899770	106.8432790	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cbf6010b-0a5d-484b-a094-0312a46c7a1f	Dinas Pemadam Kebakaran BPBD DKI Jakarta	FIRE_STATION	Jalan D.I. Panjaitan	\N	-6.2280170	106.8748830	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3ad210c7-2d98-4d73-8b0c-6ddf9f69a691	Dinas Pemadam Kebakaran DKI Jakarta Jagakarsa	FIRE_STATION	\N	\N	-6.3155100	106.8113930	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
de8fd703-b598-426f-9282-8bd3395c2b91	Dinas Pemadam Kebakaran Posko Rambutan	FIRE_STATION	Jalan Toga Asri II	\N	-6.2899570	106.8719530	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2372aaaa-585a-4d06-bed5-6b3f8434cb3f	Dinas Penanggulangan Kebakaran dan Penyelamatan Propinsi DKI Jakarta	FIRE_STATION	DKI Jakarta	\N	-6.2536980	106.8511800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a1114a8a-ade5-48e7-b765-c38a735c4739	Dinas Penanggulangan Kebakaran Pos Tanah Kusir	FIRE_STATION	Jalan Ciputat Raya	\N	-6.2500260	106.7779280	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1258e606-c4ff-4625-b7e2-e2b00e7387d4	Jembatan Besi	FIRE_STATION	\N	\N	-6.1514370	106.7943660	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9ec9f802-e985-4933-b3f0-e2dbca3ababe	Kantor Pemadam Kebakaran	FIRE_STATION	Jalan Prof. Dr. Soepomo	\N	-6.2401360	106.8459120	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a46231e5-3656-411e-be29-0bb5fa6b142b	Kantor Pemadam Kebakaran Kelurahan Kayu Putih	FIRE_STATION	Jalan Pulo Mas	\N	-6.1795760	106.8808400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
706335f6-3422-4c6d-ab34-ce9501d5be6a	Kantor Pemadam Kebakaran Kramat Jati	FIRE_STATION	\N	\N	-6.2775000	106.8714080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5918a4bb-cc17-41fb-bdcf-d46674f1b104	Kantor Pemadam Kebakaran Sektor Pasar Minggu	FIRE_STATION	\N	\N	-6.2842930	106.8378170	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0ba80a6c-77be-4756-b136-d85e61bfad46	Kantor Pemadam Kebakaran Sektor Utan Kayu Utara	FIRE_STATION	Jalan Pengayoman	\N	-6.1942160	106.8689630	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b293ebfe-ed2e-4fe2-bf71-40630bb8be4b	Kantor Sektor Pemadam Kebakaran	FIRE_STATION	Jalan pemuda	\N	-6.1928630	106.8870390	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
65d28988-4465-4d50-b4e6-fcb22c0a12ca	Kantor Sektor V Cempaka Putih - Suku Dinas Penanggulangan Kebakaran & Penyelamatan	FIRE_STATION	Jalan Rawasari Selatan Komplek Rawa Kerbo	\N	-6.1850710	106.8738560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
46fdd78f-b82d-4e27-9603-54f50cf9f5ae	Komplek Dinas Pemadam Kebakaran DKI Jakarta	FIRE_STATION	Jalan KH Zainul Arifin	\N	-6.1622180	106.8089290	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
27f32035-5027-48b3-b765-37c97f2e6bb0	Pemadam BP4 KUA	FIRE_STATION	Jalan Raya Pejaten	\N	-6.2787170	106.8304420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ea6ea518-2cc9-4664-a8cc-c4cc14de8762	Pemadam Jakarta	FIRE_STATION	\N	\N	-6.1938420	106.8056580	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1ac424a9-3c73-4b3a-b62a-75f51d9e72ff	Pemadam Kebakaran Mampang Prapatan	FIRE_STATION	\N	\N	-6.2398660	106.8267090	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
54f5ac9a-f809-479b-b087-d1cd2e27ad6f	Pemadam Kebakaran pos Jati Baru	FIRE_STATION	\N	+62 112	-6.1820000	106.8113670	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
36d3dd9a-da99-4e65-9847-f614dfa5f94c	Pos Balakar Kelurahan Palmerah	FIRE_STATION	Jalan Belibis Terusan	\N	-6.2027830	106.7924860	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a6e5438a-8a2c-46c0-9548-fa3feadd963a	Pos Damkar Duta Mas	FIRE_STATION	Jalan Wijaya	\N	-6.1508340	106.7799690	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3096d33a-34a2-4228-bef2-29af4ae67734	Pos Damkar Pasar Baru	FIRE_STATION	Jalan Lautze	\N	-6.1578210	106.8346070	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
85f65a45-e7c7-4396-8caf-f5907756a4fc	Pos Pemadam Casablanca	FIRE_STATION	Jalan Casablanca Raya No.33B	\N	-6.2219430	106.8450580	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
936d56f9-5f04-4da9-a4cc-1846ff54eff8	Pos Pemadam Kebakaran	FIRE_STATION	Jalan C	\N	-6.2005300	106.7683050	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1726334c-bdc9-47d9-8939-d3b2e083b0e4	Pos Pemadam Kebakaran Cipete	FIRE_STATION	Jalan Raya Bunga Melati	\N	-6.2697970	106.8052170	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
754c853d-d901-415f-828f-a0ecec7a7e06	Pos Pemadam Kebakaran Grogol Petamburan	FIRE_STATION	Jalan Perdana	\N	-6.1528070	106.7734940	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3399a9ce-315d-4684-a349-ca9aaea0e7b4	Pos Pemadam Kebakaran Grogol Utara	FIRE_STATION	Jalan Kebayoran Lama Utara	\N	-6.2137750	106.7778470	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a2e3aa15-f944-4b9e-8ca4-518b1f4b2011	Pos Pemadam Kebakaran Kebayoran Baru Sektor II	FIRE_STATION	Jalan Radio II	\N	-6.2489140	106.7936910	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
86068fbc-8757-4b2c-ae17-102fe9e3f12e	Pos Pemadam Kebakaran Kebon Melati	FIRE_STATION	Jalan H. Awaludin IV	\N	-6.2001060	106.8144560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
416aa7fa-9a2a-44fe-b8db-e57e23b965c3	Pos Pemadam Kebakaran Kota Bambu Selatan	FIRE_STATION	Jalan Ks Tubun I No.5	\N	-6.1869980	106.8098240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b9d3d9c2-3600-4a74-8f24-81b2601b759e	Pos Pemadam Kebakaran Sektor Kebon Jeruk	FIRE_STATION	Jalan Kebon Jeruk Baru	\N	-6.1901100	106.7726540	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b1aa5d26-ac4b-4bbd-9d7a-e87045c14c05	Pos Pemadam Kebakaran Sektor Pasar Rebo	FIRE_STATION	Jalan R.A Fadillah	\N	-6.3179400	106.8547870	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3f374f19-dd06-4586-a13c-77cc0ada8b7e	Pos Pemadam Kebakaran Tanah Abang	FIRE_STATION	Jalan Fachrudin	\N	-6.1883750	106.8135510	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
73c24e69-c817-432a-909d-b016f165609f	Pos Pemadan Kebakaran Bendungan Hilir	FIRE_STATION	Jalan Penjernihan I No.29	\N	-6.2017010	106.8087350	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9b952108-1eb8-4b97-af1d-7b71b4c31ce8	Posko Dinas Pemadam Kebakaran	FIRE_STATION	Jalan Cakrawala	\N	-6.2627480	106.8809850	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1a5780a6-bbcc-480b-bcc0-a7d54b119232	Sudin Kebakaran Pos Cipulir	FIRE_STATION	Jalan Ciledug Raya	\N	-6.2381760	106.7677730	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
fd45449f-8f82-4525-a1da-30f9746a2956	Sudin Pemadam Kebakaran Sektor Kemayoran	FIRE_STATION	Jalan Angkasa	\N	-6.1553440	106.8428890	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ae078be2-b543-404e-9135-e2cee1f5c2c2	SUDIN Penanggulangan Kebakaran dan Penyelamatan Kota Jakarta Timur	FIRE_STATION	\N	\N	-6.1932530	106.8756610	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d2a5c409-7176-4721-bdaa-11a6aec45a54	Suku Dinas Kebakaran Kecamatan Pesanggrahan	FIRE_STATION	Jalan Cenek	\N	-6.2572330	106.7572630	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dd07da86-d1fa-4c19-9298-23cf39cacabd	Suku Dinas Kebakaran Matraman Jakarta Timur	FIRE_STATION	Jalan Matraman Raya No. 132	\N	-6.2096300	106.8593020	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
59fb3b59-8ee3-48fb-9bc6-28ca924f5bec	Suku Dinas Pemadam Kebakaran	FIRE_STATION	Jalan Raya Pasar Jumat	\N	-6.2887010	106.7750180	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
baef33a9-cff1-4930-ba57-3d0637e4058f	Suku Dinas Pemadam Kebakaran Jakarta Barat	FIRE_STATION	Jalan Tanjung Duren Raya	\N	-6.1733900	106.7878000	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e60676b8-21c1-4b16-8bff-07e3a46bb3ac	Suku Dinas Pemadam Kebakaran Jakarta Pusat	FIRE_STATION	\N	\N	-6.1906250	106.8384560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e869a9bf-41e1-4629-a466-15c14de83dcd	Suku Dinas Pemadam Kebakaran Serdang	FIRE_STATION	Jalan Lapangan Pors.	\N	-6.1625130	106.8631770	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e38eb4fc-cfdc-4013-8300-9638a186455c	101 Urban Jakarta	BUS_STOP	\N	\N	-6.1576480	106.8946010	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d8951206-bc7b-4217-ad06-cd2d173f850d	18 Office	BUS_STOP	\N	\N	-6.2991470	106.8320770	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f41118d4-17ba-4b77-8984-1abd67080d28	ABA	BUS_STOP	\N	\N	-6.1940840	106.8394630	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
aac20f28-bb45-4e39-9d8b-ca9ebe3dcebb	Acacia Residence	BUS_STOP	\N	\N	-6.2633210	106.7567730	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
27ac179c-bf44-46a6-91a9-444d602721b0	ACC Simatupang	BUS_STOP	\N	\N	-6.3044600	106.8486000	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f771cb56-c811-4f60-91c3-d6e15ccbfc94	ACE Hardware Kelapa Gading	BUS_STOP	\N	\N	-6.1570640	106.8990010	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5d9d26db-dd7f-4256-8655-a3aab255bb55	Adhyaksa VI	BUS_STOP	\N	\N	-6.2988430	106.7778120	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a2030571-e380-4898-a4b9-f2e85cc60e2e	Agus Salim	BUS_STOP	\N	\N	-6.1865860	106.8251090	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f37f471f-33de-44a8-a75a-6876236af18a	Ahmad Yani Bea Cukai 1	BUS_STOP	\N	\N	-6.2054070	106.8739790	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e6773741-a2c0-4a2f-833a-e810b47ca6f7	Ahmad Yani Bea Cukai 2	BUS_STOP	\N	\N	-6.2055210	106.8736190	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d9934729-c6a8-4036-94bc-c22dfcc9db2b	Ahmad Yani Pisangan Baru	BUS_STOP	\N	\N	-6.2114830	106.8737450	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
63ed373e-f346-43d5-8f0d-1e0b6d75b7ff	Akper Fatmawati Pondok Labu	BUS_STOP	\N	\N	-6.3131870	106.7993100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
37e68e98-ef41-44a9-a89c-9779eec8a1e5	Akses Bawah Flyover Raya Bogor	BUS_STOP	\N	\N	-6.3076850	106.8645570	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2d4313b9-24c6-4d57-8e8d-77cc8d9637a8	Akses Jembatan Ciliwung Balekambang	BUS_STOP	\N	\N	-6.2835540	106.8494500	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9552e892-7690-44ae-8c93-a7c20b0d813b	Al Barkah	BUS_STOP	\N	\N	-6.2198520	106.8457720	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
69451d36-e602-4e8b-b59c-66d4e10a8a36	Al Izhar Pondok Labu 1	BUS_STOP	\N	\N	-6.3115790	106.7909390	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
10760bf2-68a7-4471-ad44-09264b35b42b	Al Jabr Islamic Scholl	BUS_STOP	\N	\N	-6.3084030	106.8036850	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bd4198d4-4d48-4ad4-bde2-688048960100	Al Mahbubiyah	BUS_STOP	\N	\N	-6.2918210	106.8125670	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cc78abc2-4e12-43a3-a133-7363d1899c6d	Alfurqon	BUS_STOP	\N	\N	-6.1847940	106.8443300	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
499d8a2c-9c9c-4ce7-9001-ee036b8e1aeb	Ambasador	BUS_STOP	\N	\N	-6.2241610	106.8266530	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
82705894-2903-4cd2-9aec-296dee896149	Ampera 1	BUS_STOP	\N	\N	-6.2920320	106.8178180	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f24678c2-6ed7-467a-b292-b52d0cdc3f5a	Ampera 2	BUS_STOP	\N	\N	-6.2926610	106.8157900	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d8423f47-a706-4f8c-9f5f-df49c476c8f4	Ampera 3	BUS_STOP	\N	\N	-6.2912840	106.8170980	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ef34d88e-732e-4636-b170-80e1489dbdd9	Ampera Garden	BUS_STOP	\N	\N	-6.2887990	106.8181480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
59c871f7-bc37-417a-8f5d-e2cbed79cfae	Andara Margasatwa 1	BUS_STOP	\N	\N	-6.3134710	106.8036900	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c1371603-2a5e-46db-a101-252fd08ccbfd	Andara Margasatwa 3	BUS_STOP	\N	\N	-6.3128560	106.8034380	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f645a25f-0665-4e91-a6f5-df3b30a5407c	Andara Raya	BUS_STOP	\N	\N	-6.3145190	106.8037010	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
44c84d7d-df8e-4683-afe2-956f4c87234b	Angkasa	BUS_STOP	\N	\N	-6.1567140	106.8453070	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5f27dc4e-3d5a-488c-b07b-e97f0db758cb	Anjungan Jambi	BUS_STOP	\N	\N	-6.2998170	106.8926160	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ef029031-79d6-4583-9956-9a300f04af31	Antena II	BUS_STOP	\N	\N	-6.2503300	106.7916300	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d8575434-194a-4c81-8419-cc85e584102b	Apartemen Kapitol Kwitang	BUS_STOP	\N	\N	-6.1805520	106.8391660	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
283402d4-e9e9-42c0-8a5a-16f910bce54e	Apartemen Simprug Teras	BUS_STOP	\N	\N	-6.2321520	106.7888310	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d7eb18f0-f6fb-42e3-8fa4-b1ce994b482e	Aries Utama	BUS_STOP	\N	\N	-6.1973850	106.7514260	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
33872e8f-889d-4dd0-ab09-d0e5dbb3768b	Ariobimo Sentral	BUS_STOP	\N	\N	-6.2272450	106.8333450	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
080b5661-1887-4e4f-aa4f-755c22a40ba0	Arion Mall	BUS_STOP	\N	\N	-6.1936720	106.8905930	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
46fd1d14-d583-4fca-afb2-4eab85ebb9d1	Arsip Nasional RI 1	BUS_STOP	\N	\N	-6.2794300	106.8198990	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
50f817f5-295f-4400-b1b6-04f8b279a3f2	Arteri	BUS_STOP	\N	\N	-6.2183910	106.7775820	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
29d8caa7-d633-40bc-9fd0-fc2b3185a2c2	ASEAN	BUS_STOP	\N	\N	-6.2399160	106.7991050	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
85e72ca8-4cb1-42a6-a29b-f1d0c51e0720	Asem	BUS_STOP	\N	\N	-6.2714870	106.8086160	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
25ecf4e4-18d0-4653-8d17-571df42467e7	ASMI 1	BUS_STOP	\N	\N	-6.1716890	106.8889050	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e69c2b13-6285-4ab1-98f7-dbef41bceb5b	ASMI 2	BUS_STOP	\N	\N	-6.1721460	106.8889420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d5895885-5fba-4dff-9dfb-2d940d7058f3	Asrama Haji Pondok Gede	BUS_STOP	\N	\N	-6.2905100	106.8882630	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8453bcfd-3fc0-47d9-9030-cfa7924eb0cf	Atrium 1	BUS_STOP	\N	\N	-6.1774780	106.8409600	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bd3a26ab-b204-47d1-97a8-c3651b9d914d	Atrium 2	BUS_STOP	\N	\N	-6.1768900	106.8404420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7b3be76a-32e9-4909-bc70-f47426d9a2be	AURI Jatibaru	BUS_STOP	\N	\N	-6.1829850	106.8140700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0e938802-7c86-48a8-9270-a8e4b6ae48d2	Auto 2000	BUS_STOP	\N	\N	-6.2592200	106.7892200	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0b81e605-d11b-4dde-9024-72104da771db	Awab Dalam	BUS_STOP	\N	\N	-6.2248700	106.8696940	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
00b7eaf2-76b7-4409-b1d3-d71159481af1	Awaludin 2	BUS_STOP	\N	\N	-6.1991750	106.8146350	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
06476f81-337b-495a-87a0-512c04f6a082	Azhari Islamic School 1	BUS_STOP	\N	\N	-6.3051860	106.7778900	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a2a92218-c28a-4cc0-9c25-af74669f1f5d	Bacang Lubang Buaya	BUS_STOP	\N	\N	-6.2889450	106.8969440	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
11aae266-fadf-4c08-8f07-4db007d1f6a5	Badan Diklat Kejaksaan RI	BUS_STOP	\N	\N	-6.3043820	106.8209440	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dca113dd-72ff-4356-9507-f64dc3622790	Badan Penghubung Sulawesi Tengah	BUS_STOP	\N	\N	-6.1750290	106.8073400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
aceb1c6d-a06b-47da-a1b6-80a263011e61	Badan Restorasi Gambut RI	BUS_STOP	\N	\N	-6.1914400	106.8332290	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
08a0fece-cc1d-47e3-a6a1-6b2f6007c00b	Balai Kartini	BUS_STOP	\N	\N	-6.2347130	106.8246210	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
eda6bde9-ce4e-4768-9843-ab127892ce7f	Balai Kota	BUS_STOP	Jalan Medan Merdeka Selatan, Central Jakarta, 10110	\N	-6.1804980	106.8263730	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9263c562-e43d-4d08-afd0-6d919c563931	Balai Kota 1	BUS_STOP	\N	\N	-6.1806210	106.8284310	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c3214c89-f26b-44b5-943b-5432a842236b	Balai Pertamina	BUS_STOP	\N	\N	-6.2296210	106.7905280	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ac4816b7-0958-4c02-b41b-2a48bd0a199b	Balai Sudirman	BUS_STOP	\N	\N	-6.2270200	106.8473560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
45503651-9e08-423c-972c-6875037b6a97	Bali Mester	BUS_STOP	Jalan Jatinegara Timur, East Jakarta, 13350	\N	-6.2157260	106.8663210	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ea88145d-9018-4b49-a1df-24ac9f2b91a3	Bangau VI	BUS_STOP	\N	\N	-6.1692890	106.8427180	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f9b8142e-77c9-428f-8ca5-04aa0a736b88	Bango Raya	BUS_STOP	\N	\N	-6.3108380	106.8035200	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
23bc2949-a81c-4e98-a40a-d1237386b6c5	Bangunan Timur 1	BUS_STOP	\N	\N	-6.1896340	106.8855100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d3c99827-1f17-455d-a50d-0529f40d5332	Bank Indonesia 1	BUS_STOP	\N	\N	-6.1819590	106.8231810	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
37e53a38-acca-408d-816e-2589c77d0278	Bank Indonesia 2	BUS_STOP	\N	\N	-6.1824500	106.8227550	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1ce88536-e7d1-4fe6-a543-be8d6436ec0a	Bapindo Menteng	BUS_STOP	\N	\N	-6.1870890	106.8356080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3cb3ddbe-69be-42bd-a102-e2e9e124be52	Barito Park	BUS_STOP	\N	\N	-6.2449010	106.7938620	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6aef8cf1-21d6-4ddd-bd0d-40d86e8f1aae	Batan H Kaman	BUS_STOP	\N	\N	-6.2965510	106.7733800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
42bfe4d9-bb2a-474b-b4a2-2c1632ad5c68	Batu Merah IV	BUS_STOP	\N	\N	-6.2621240	106.8517630	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
05caed35-857d-4a98-b799-ed8f44f118b4	Baung	BUS_STOP	\N	\N	-6.3018930	106.8363220	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
49a639ad-81fe-41ac-9b87-375d405efa46	BBPK Kemenkes	BUS_STOP	\N	\N	-6.3022560	106.7980310	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
40cae292-49fa-47c6-8ea7-464233913914	BBPK Kemenkes DKI	BUS_STOP	\N	\N	-6.3019220	106.7979780	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
29f65465-298f-4580-be71-b7ac721d3909	Bella Terra	BUS_STOP	\N	\N	-6.1752430	106.8956870	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e5374c88-8630-4b8d-9c66-94565734e9eb	Bendungan Hilir	BUS_STOP	\N	\N	-6.2170750	106.8153750	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ac1ddef2-04f7-4b46-93d4-1d3ead0892a2	Bercabuana Sakti	BUS_STOP	\N	\N	-6.2700860	106.7654900	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3f521f29-420a-4329-bde0-f3a06103a7aa	Bermis	BUS_STOP	\N	\N	-6.1781940	106.8985530	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
60faec9a-2752-4f71-a613-650470ecdd50	Beverly Tower	BUS_STOP	\N	\N	-6.2917620	106.7863540	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2087f68c-a139-4f6e-8c7f-1d0afe0bc5b2	Bidara Cina	BUS_STOP	\N	\N	-6.2297630	106.8672310	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ca590da3-fc34-4cfe-a505-b0c53486d913	Bintaro	BUS_STOP	\N	\N	-6.2712280	106.7513620	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b7f6b298-9252-4d77-8b3b-491aa7ca75f1	Bintaro Gang Masjid	BUS_STOP	\N	\N	-6.2702990	106.7521290	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
45673406-02ee-44bc-805c-f687ce9e7a3b	Bintaro Kodam	BUS_STOP	\N	\N	-6.2601500	106.7659160	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b7b4e614-00af-49d6-b456-131d5cf0e8f8	Bintaro Park View	BUS_STOP	\N	\N	-6.2579120	106.7596890	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
84caa029-6441-4f4c-8059-484ba792bc3a	Binus University	BUS_STOP	\N	\N	-6.2018120	106.7826430	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d406bbeb-0d5b-44f1-99a5-180932232920	BKKBN 1	BUS_STOP	\N	\N	-6.2529020	106.8808400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d9ba83a4-901b-446b-b027-d339dbfe5e9b	BKKBN 2	BUS_STOP	\N	\N	-6.2531030	106.8810800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7581a96c-5428-4100-9bbb-bb44f4e73ad2	BKN 1	BUS_STOP	\N	\N	-6.2580090	106.8695530	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9d48c242-0ded-475a-b284-fe88df77d79d	BKN 2	BUS_STOP	\N	\N	-6.2581960	106.8698980	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4071cb6b-d051-4162-8879-db2ebcdbc296	Blok M	BUS_STOP	\N	\N	-6.2433120	106.8019980	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5d2f8d18-856a-430b-a713-1ebece278cbc	BNI Syariah	BUS_STOP	\N	\N	-6.2272210	106.8329260	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1dace70b-8081-4eed-9347-3a7f7ae39ef2	BNN 2	BUS_STOP	\N	\N	-6.2456660	106.8710180	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e17dbb20-bff0-475d-9b46-b3d5e92be2a8	Bona Indah	BUS_STOP	\N	\N	-6.3011480	106.7805270	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
317c8473-90ac-4f6a-8e2c-29ab749d059a	BonaVista	BUS_STOP	\N	\N	-6.2975430	106.7831340	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
33cd5867-351a-4992-9996-ac6734953b68	Boulevard Bukit Gading Raya	BUS_STOP	\N	\N	-6.1551240	106.8956850	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8b407db3-b068-4d80-a15d-ab3127524936	Boulevard Inspeksi Kali Sunter	BUS_STOP	\N	\N	-6.1510940	106.8890040	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c08c4cb9-fee4-4d99-b22d-78950824429c	BPHN	BUS_STOP	\N	\N	-6.2597150	106.8682950	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a046f21e-9692-470a-9088-e80a0b28667d	BPJS Kesehatan Sultan Hasanudin	BUS_STOP	\N	\N	-6.2425640	106.8023210	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0058b213-d546-4784-9c05-d35cb7395484	BRI BPKP	BUS_STOP	\N	\N	-6.1922680	106.8703350	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
94d78fd6-31d0-4ae1-a19a-6410bc9b6e92	BSI	BUS_STOP	\N	\N	-6.2377200	106.7622570	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
84058cdc-26d5-4fb6-96bb-a65408cd85c3	Budi Utomo	BUS_STOP	\N	\N	-6.1660560	106.8389620	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
098f211f-148a-4fe8-908b-cb35391bcbcd	Budiwarman 1	BUS_STOP	\N	\N	-6.2791560	106.8702040	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b2e142d1-3dc1-459a-95a5-da5eacc65f81	Bujana Tirta	BUS_STOP	\N	\N	-6.2038440	106.8786610	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ad84b867-01d4-4e55-a23f-87e79d85cdee	Bukit Duri	BUS_STOP	\N	\N	-6.2155240	106.8629080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
90e35867-0786-43ac-ae5b-0c29e202394b	Bulak Rantai	BUS_STOP	\N	\N	-6.2847360	106.8712000	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c950e4e4-7676-4815-9928-9b8ae3fce27e	Bulog	BUS_STOP	\N	\N	-6.2376660	106.8292070	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bcb5c98a-10d2-4fea-8d94-bf9e557dfc32	Bunda Hati Kudus Jelambar	BUS_STOP	\N	\N	-6.1655520	106.7848400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
82d70d45-a185-478a-ac18-c06f162a5791	Bundaran Senayan	BUS_STOP	\N	\N	-6.2278790	106.8009790	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
12ed3c03-ac2e-4d03-8fdc-d554b646486e	Bundaran Senayan 1	BUS_STOP	\N	\N	-6.2274880	106.8018290	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c6a88241-4357-4e38-a89e-90f9e45080dd	Bundaran Senayan 2	BUS_STOP	\N	\N	-6.2278010	106.8007040	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a303a024-c1cd-4a45-a454-5b56d2939056	Bundaran Senayan 3	BUS_STOP	\N	\N	-6.2284300	106.7999520	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8490a781-3772-485c-9fe6-b51fbb5c4259	Bungur	BUS_STOP	\N	\N	-6.2526740	106.7816460	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
045ff3e8-a2ad-4b76-ad95-ff25aad43e01	Bus to International Soekarno-Hatta Airport	BUS_STOP	\N	\N	-6.1797870	106.7923760	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b58c92e8-e117-47a3-807d-9ef0b03ee586	Bus Wisata	BUS_STOP	\N	\N	-6.1600960	106.8194060	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2c8176f2-d5c7-41c0-8c31-71102eda428a	Carrefour Lebak Bulus	BUS_STOP	\N	\N	-6.2875590	106.7767830	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ec472964-a5e0-4c28-a8d0-5ae209bf92ac	Carrefour Pejaten Barat	BUS_STOP	\N	\N	-6.2678920	106.8453240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7eb52932-240d-4525-abab-a6c13f04f900	Casablanca	BUS_STOP	\N	\N	-6.2242180	106.8445630	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8048a525-464a-41cc-b4be-bb1211e260dd	Cawang	BUS_STOP	\N	\N	-6.2459020	106.8712680	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
525a2a85-a576-403a-be51-67f4cd91dee3	Cawang Baru	BUS_STOP	\N	\N	-6.2436380	106.8687740	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9faa439a-85d5-4379-8a48-fcdacb5cf090	Cawang Blue Bird	BUS_STOP	\N	\N	-6.2488470	106.8779430	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c6593a5a-58a8-4717-aa39-0ec176353979	Cawang Blue Bird 2	BUS_STOP	\N	\N	-6.2488660	106.8775300	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bb1a9357-f9d9-4138-bdc3-32278ed56edf	Cawang Cililitan	BUS_STOP	\N	\N	-6.2577420	106.8699980	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
023b0521-34cb-434a-8b0a-08a90f0acd54	Cawang Sentral	BUS_STOP	\N	\N	-6.2504920	106.8735180	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7ba9892b-e92f-4b3e-8aea-91a7dc3f840a	Cawang Sentral 1	BUS_STOP	\N	\N	-6.2503350	106.8738700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
72005860-ab0c-4a62-9a83-849e93e892de	Cawang Sentral 2	BUS_STOP	\N	\N	-6.2496660	106.8736250	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
485e3da3-c2dd-41da-8347-f4cc952ba661	Cempaka	BUS_STOP	\N	\N	-6.2775410	106.7622300	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d777c08e-081d-4fbb-98fa-788f84f556ac	Cempaka Baru	BUS_STOP	\N	\N	-6.1703910	106.8666140	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bc54e277-e7fb-45cf-9fa9-d7cce0784be6	Cempaka Mas	BUS_STOP	\N	\N	-6.1665630	106.8759640	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
86592e3d-2c56-4a52-9eff-827b749555fe	Cempaka Putih	BUS_STOP	\N	\N	-6.1741610	106.8764690	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
267086b5-7a48-4400-bff8-c628ebbf713a	Cempaka Putih Tengah	BUS_STOP	\N	\N	-6.1767360	106.8644400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1d6c2ebc-f838-4b6f-bc37-1999d0a27252	Child Care Pre School	BUS_STOP	\N	\N	-6.2575700	106.8008610	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5657d607-1dbf-4150-892d-ee76738a2c0c	Cideng Timur	BUS_STOP	\N	\N	-6.1665750	106.8108040	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d9f4a6ba-0811-4530-9294-45f3831d0f7b	Cikajang Wolter Monginsidi	BUS_STOP	\N	\N	-6.2391100	106.8107580	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2efdaa46-ef74-4fcd-8686-4475a7905169	Cipulir	BUS_STOP	\N	\N	-6.2378080	106.7653360	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e211cccb-c665-4091-9e3a-78cc00455285	Cipulir 1	BUS_STOP	\N	\N	-6.2378790	106.7749900	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3ca837fc-0cfd-4bb9-9637-801fa3bafe2b	Cirendeu Permai	BUS_STOP	\N	\N	-6.2895660	106.7689450	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c3c4ee8b-6931-4c15-90a5-d6523d020267	Classic Hotel	BUS_STOP	\N	\N	-6.1623080	106.8300700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ebc0d292-a08b-4a32-a7c0-12e3d711c19c	Condet Raya	BUS_STOP	\N	\N	-6.2809690	106.8551700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
50ec7b9f-b246-4867-b316-68b29e5df638	Contennial Tower	BUS_STOP	\N	\N	-6.2303580	106.8202480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c833324b-b31d-4b09-8654-293fec54f4ea	CSW 1	BUS_STOP	\N	\N	-6.2398850	106.7984420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
16d5c08f-87cd-4b31-b6f5-457edffb9c9e	CSW 2	BUS_STOP	\N	\N	-6.2398880	106.7979100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9d9cdaa0-4446-4dbd-b835-21a632099495	Damai	BUS_STOP	\N	\N	-6.1633440	106.7751130	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
579aba9f-b0dc-4ce0-b24d-c9ad639cbbcc	Dammara	BUS_STOP	\N	\N	-6.2541580	106.8314210	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5b0ccc13-142e-4395-9887-50d3070d4657	Dapsus 1	BUS_STOP	\N	\N	-6.3010730	106.7947950	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d4470ecc-a317-4b46-8630-50a065a41c15	Dato Tonggara	BUS_STOP	\N	\N	-6.2839180	106.8722200	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a931cabb-db64-496f-9481-728b753bcea2	Dewan Masjid Ciracas	BUS_STOP	\N	\N	-6.3096730	106.8791200	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
42f31cae-14e9-48c0-83a4-35b5ab611eb4	Dharma Bakti Cijantung	BUS_STOP	\N	\N	-6.3187470	106.8646140	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c669c786-2278-4480-a9b3-1f6479695349	Dukuh 5	BUS_STOP	\N	\N	-6.2898850	106.8775140	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
808d7f50-f2af-4468-bffc-fe63fce7fb6a	Duri Kepa	BUS_STOP	\N	\N	-6.1852710	106.7684310	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a0af1aad-4ae0-4ace-b6bf-6f06bb714268	Dwijaya	BUS_STOP	\N	\N	-6.2622950	106.7885120	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b0514195-943f-49fa-a2ee-f94321d956f3	Flyover Raya Bogor	BUS_STOP	\N	\N	-6.3065260	106.8657510	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cc5951b1-7484-45a6-83de-bb1577c4c434	Flyover Slipi Kemanggisan	BUS_STOP	\N	\N	-6.1895910	106.7974230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f5f02bf8-d41d-4897-8c87-f4269e4ca4bd	Gang Ali	BUS_STOP	\N	\N	-6.3076430	106.8764520	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
86d52eed-b232-43da-8977-4bc7a491a22c	Gang Ayama	BUS_STOP	\N	\N	-6.2721060	106.8670860	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ded2b77b-d958-4eb8-aea6-9c81f65044a1	Gang L Utan Panjang Timur	BUS_STOP	\N	\N	-6.1669400	106.8525780	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f1580fe2-7a78-491d-8153-e92b71847d15	Gang Manggis XIV Tanjung Duren	BUS_STOP	\N	\N	-6.1786830	106.7837100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1cc04b6c-68b8-4a7d-9654-456ccbefd19a	Gang Samudera Casa Goya	BUS_STOP	\N	\N	-6.1989490	106.7777800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9c019ace-b724-4d1d-a23a-0c75e321b6bc	Gang Sawo Joglo	BUS_STOP	\N	\N	-6.2177010	106.7503120	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d05e01b7-5158-49f4-9d56-2162a8464107	Garuda	BUS_STOP	\N	\N	-6.1609700	106.8481660	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
21286fe6-618c-4bd7-86a5-ea7c96c6b8ac	Gedung Arsip (Bus Wisata)	BUS_STOP	\N	\N	-6.1535470	106.8173800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5d84301b-746c-4af0-8f3a-a3c4b07bdce1	Gedung Serbaguna Gempol	BUS_STOP	\N	\N	-6.3118980	106.8940420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9957384d-5ce2-4622-a471-e0208298d12a	Gelanggang Remaja Grogol Petamburan	BUS_STOP	\N	\N	-6.1783620	106.7809260	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7a61132c-ce99-471b-8c28-c57e0a5a06e3	Gelora Hall Basket	BUS_STOP	\N	\N	-6.2152990	106.7982190	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
befd57db-e8f8-4a46-90b5-47012b1c465b	Gempol	BUS_STOP	\N	\N	-6.3073080	106.8940690	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
120ef477-c6cd-4eef-af67-cf15280fbd91	Gerbang Tol Bambu Apus 2	BUS_STOP	\N	\N	-6.3081360	106.8964750	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
93aeb7f4-660b-472b-aac1-481145a476b7	Gerbang Tol Tanjung Duren	BUS_STOP	\N	\N	-6.1731380	106.7904800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
019c8884-6f82-47af-8333-f0d608bcc07c	Gereja Reformed Injili Indonesia	BUS_STOP	\N	\N	-6.1531010	106.8443500	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0bbe1241-b5f5-4817-a015-5432c62db805	Gereja Toraja Kelapa Gading	BUS_STOP	\N	\N	-6.1695510	106.8881530	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2aa9b1c5-bbf3-4911-93f0-5a3093c73056	Gg Lilin	BUS_STOP	\N	\N	-6.1509990	106.8354780	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
89fe1d72-a676-48af-8f36-851f80a871c5	Gg. H. Amsar	BUS_STOP	\N	\N	-6.2187110	106.7709500	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f9fe3b4d-291f-49a8-ad3f-3f2cf1e6a84c	Gg. T Palmerah	BUS_STOP	\N	\N	-6.2044500	106.7830000	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a916d5f8-0a9e-4409-b615-0e74a19b3844	Gg. U Palmerah	BUS_STOP	\N	\N	-6.2026820	106.7827900	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4525e56e-c265-4b63-ba31-8573adcf6b77	Golden Truli	BUS_STOP	\N	\N	-6.1631430	106.8382030	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7925208d-a3af-4db1-8706-479a445659d5	Golden Truly	BUS_STOP	\N	\N	-6.1620300	106.8400560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
826ae72a-fcae-4475-b075-a65dd6e8c090	Gracious	BUS_STOP	\N	\N	-6.1538650	106.8078900	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
677d8205-baef-40d3-b5f6-2af234c7daca	Graha Kirana	BUS_STOP	\N	\N	-6.1503410	106.8875530	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a9b53680-49d2-4497-a30a-55cfbaebc0fa	Graha Menpora	BUS_STOP	\N	\N	-6.2140860	106.7989150	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d8edc656-6994-46fc-9dc1-92f9bf5ed1e1	Graha Sindu BPK Penabur	BUS_STOP	\N	\N	-6.1598820	106.8345840	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
959c4e6e-9777-44f6-8a69-f34b1fe5e7b2	Grogol	BUS_STOP	\N	\N	-6.1668290	106.7895650	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
73cba0b4-6d13-42b6-b772-e08724b960c8	Grogol Reformasi	BUS_STOP	\N	\N	-6.1673320	106.7882640	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3ad03574-0c87-4fb1-8cc3-2ccff0883c1f	H Soleh I Sukabumi Selatan	BUS_STOP	\N	\N	-6.2196580	106.7784700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
69a9d2cd-3a70-45ee-b028-96cc48a037bd	Halte Sekolah	BUS_STOP	\N	\N	-6.1697800	106.8174500	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e543d7d5-8eac-480f-908d-c65d763a3887	Harmoni	BUS_STOP	\N	\N	-6.1659510	106.8204520	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
16cf4204-a613-4c1d-b86e-f23e45e62669	Institut Kesehatan Indonesia	BUS_STOP	\N	\N	-6.1541100	106.8939950	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6bee95d3-2d95-401f-a35c-c06482b8c9fe	Jalan Green Mansion	BUS_STOP	\N	\N	-6.1582700	106.7637920	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4f3b494d-560e-4a4c-9d95-2a8a800f0ab1	Jalan Haji Ung	BUS_STOP	\N	\N	-6.1642430	106.8529590	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2cfc998c-54ae-471e-9f31-4f0e6ccdbc5f	Jalan Kalibaru Timur VII	BUS_STOP	\N	\N	-6.1668010	106.8522530	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4c6144ee-5d5b-46e8-9d9f-52a2565dc8e0	Jalan Perdana Kusuma	BUS_STOP	\N	\N	-6.1546180	106.7702010	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
1ffff35d-e4dc-40af-be3d-4e0da593776d	Jalan Pesing Polgar	BUS_STOP	\N	\N	-6.1576220	106.7674380	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
631ca2d4-5327-482b-817e-040dab354e9d	Jalan Tanjung Gedong	BUS_STOP	\N	\N	-6.1666790	106.7937490	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6073006e-4d75-49a6-8a0a-aef3fdd35265	Jelambar	BUS_STOP	\N	\N	-6.1665410	106.7865480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
651c6036-9b24-4678-9c7c-f92830b54955	Jelambar 1	BUS_STOP	\N	\N	-6.1664610	106.7870700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
17de2195-e6e8-4512-b703-e4e6c647d9f5	Jembatan Besi	BUS_STOP	\N	\N	-6.1519990	106.7949400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
505836cf-1506-4aad-aac8-27f852f329aa	Jembatan Genit 2	BUS_STOP	\N	\N	-6.1521920	106.7712040	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6c8746f9-fbca-4025-afbf-9e8d48d75194	Jln. Angkasa Bundaran Kemayoran	BUS_STOP	\N	\N	-6.1560190	106.8506960	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c24e8bd9-efca-4e01-b1cc-d772c96f2541	Jln. Boulevard Bukit Gading Raya	BUS_STOP	\N	\N	-6.1632930	106.8921580	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
38a469b9-6c1a-43be-9042-ea848a512e68	Jln. Casablanca IX	BUS_STOP	\N	\N	-6.1603560	106.8938240	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8c5d6ddd-1b5a-4353-9793-a6d82fd3a941	Jln. Hadiah Utama II	BUS_STOP	\N	\N	-6.1615010	106.7798700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6f25e3bc-ed5c-4a85-9093-b90a79e18e20	Jln. Indraloka Gg. VIII	BUS_STOP	\N	\N	-6.1542310	106.7787100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
66811904-a1ea-4dc1-abe9-6513c1816fc9	Jln. Jelambar Barat IIIB	BUS_STOP	\N	\N	-6.1503480	106.7832100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d362398d-0d70-4c77-ad63-9f803cca182d	Jln. Jelambar Utama Sakti VIII	BUS_STOP	\N	\N	-6.1537890	106.7790800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
6acdc37d-3aaf-4001-92b2-bc3eac6c95ec	Kampung Irian Gang IV	BUS_STOP	\N	\N	-6.1550840	106.8616370	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
388d2cad-a98c-4b92-9029-b1cb966db715	Kelurahan Serdang	BUS_STOP	\N	\N	-6.1588750	106.8561870	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bd3bb9f8-644d-48c2-b735-b96402246b7c	ASEAN Headquarters	TRAIN_STATION	\N	\N	-6.2387740	106.7984460	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
67af303e-f79d-4e9d-9ecd-07cf337972b1	Bendungan Hilir	TRAIN_STATION	\N	\N	-6.2150260	106.8179480	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f89e10cd-ee4a-4559-a9eb-e698b580c583	Blok A VISA	TRAIN_STATION	\N	\N	-6.2557790	106.7971400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e7e85a78-5906-44a0-bb3e-7de63278b8c4	Blok M BCA	TRAIN_STATION	\N	\N	-6.2444640	106.7981330	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ccf4ed22-16ad-4a4b-a13a-934263443fe9	BNI City	TRAIN_STATION	Jalan Talang Betutu, Central Jakarta	\N	-6.2015940	106.8197170	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
f6dc6df6-f3c1-4b59-bd2a-e09021c4490e	Boulevard Selatan	TRAIN_STATION	\N	\N	-6.1691930	106.8998730	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
96aaadce-7f98-4188-a4ff-801e36eecebc	Bundaran HI Bank Jakarta	TRAIN_STATION	Jalan M.H. Thamrin, Central Jakarta	\N	-6.1918640	106.8230080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a8dfc51c-4030-4151-9a6c-98a05422597b	Cawang	TRAIN_STATION	DKI Jakarta	\N	-6.2420730	106.8586770	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
266c1f2d-0902-4383-8776-7b5119dfb800	Cikini	TRAIN_STATION	Jalan Pegangsaan Barat	\N	-6.1985170	106.8412430	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
579d502f-6c25-4183-933d-1d040094c2ab	Cikoko	TRAIN_STATION	Jakarta	\N	-6.2434720	106.8570720	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cfb0fccd-be43-499b-a2b1-bec025331955	Ciliwung	TRAIN_STATION	Jakarta	\N	-6.2434460	106.8639700	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
577ac78f-888b-4e18-9f92-4be1c88679e3	Cipete Raya TUKU	TRAIN_STATION	\N	\N	-6.2783600	106.7973160	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bba8da92-9991-4125-9afe-c6b59bc3759f	Dukuh Atas Bank Syariah Indonesia	TRAIN_STATION	Jakarta	\N	-6.2048280	106.8255300	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9ed6a9f1-3a76-4c66-881c-a06006eccfed	Dukuh Atas BNI	TRAIN_STATION	\N	\N	-6.2007960	106.8227880	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
96a858f4-fe22-4a2a-ae54-6a90873ea43a	Duren Kalibata	TRAIN_STATION	Jalan Pengadegan, DKI Jakarta, 12770	\N	-6.2552010	106.8551670	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
70e2c3fe-d0dc-4e4b-b376-3c6e1e2206bb	Duri	TRAIN_STATION	Jalan Kali Anyer, DKI Jakarta, 11260	\N	-6.1552760	106.8012970	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
665e75d8-5bf9-4d4a-9549-11eb6eabc9dc	Equestrian	TRAIN_STATION	\N	\N	-6.1835530	106.8913540	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
2183c340-ec47-4604-b201-f6c9398f52fe	Fatmawati Indomaret	TRAIN_STATION	\N	\N	-6.2924510	106.7924640	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b51cd385-2359-4e79-bf27-81f5cbaa0db4	Gambir	TRAIN_STATION	Jalan Merdeka Timur	\N	-6.1766550	106.8306470	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
7f6f7b73-de7f-4c3b-ad90-541608136bb1	Gang Sentiong	TRAIN_STATION	Jalan Kramat Pulo Dalam Buntu, Kramat, Senen, DKI Jakarta, 10450	\N	-6.1860380	106.8507630	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b42d09f2-0e8e-42e0-9e18-0d655a3ed6a5	Gondangdia	TRAIN_STATION	Jalan Srikaya I	\N	-6.1859110	106.8325660	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
3f6ec74a-d17f-425f-8a45-40d148bbcd8c	Grogol	TRAIN_STATION	Jalan Prof Dr Latumenten	\N	-6.1620350	106.7896100	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
00ff9649-8a58-4acb-a3bc-c9b30cfcdf04	Haji Nawi	TRAIN_STATION	\N	\N	-6.2666950	106.7973260	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c7c70bb4-bafb-44da-b112-d8f82d6bd72a	Halim	TRAIN_STATION	\N	\N	-6.2456350	106.8844880	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bf04d8a9-d3ac-43c6-8ff5-dd6e52e893ea	Harmoni	TRAIN_STATION	Central Jakarta	\N	-6.1657290	106.8202430	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
e06a9355-a8aa-434c-8113-2b55e0959b6e	Istora Mandiri	TRAIN_STATION	Jalan Jend. Sudirman, South Jakarta	\N	-6.2223900	106.8086230	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9aa11c06-e1f8-415a-bc66-03be5f05115d	Jatinegara	TRAIN_STATION	Jalan Bekasi Timur Raya	\N	-6.2149250	106.8703390	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d3e2a2d6-5585-44fa-a91e-bbed453900e7	Juanda	TRAIN_STATION	Jalan Ir H Juanda I	\N	-6.1666750	106.8304610	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
db9a4275-9486-49af-a875-700d10e5053a	Kampung Rambutan	TRAIN_STATION	Jakarta	\N	-6.3095490	106.8843800	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
9208ac02-fdae-4c15-8ad2-1827cea7785a	Kebayoran	TRAIN_STATION	DKI Jakarta	\N	-6.2372300	106.7825340	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
04b44bf1-5736-4dc2-a8ee-0b3b7835d49f	Kemayoran	TRAIN_STATION	Jalan Garuda Raya	\N	-6.1616780	106.8415200	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ef189358-337f-4030-9a98-c21164866387	Klender	TRAIN_STATION	Jalan Bekasi Timur	\N	-6.2133190	106.8994130	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
85114605-c068-4c3d-a33f-ec8faa9d1f5e	Kramat	TRAIN_STATION	Jalan Pramuka Jati	\N	-6.1935660	106.8564500	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4da1aae8-a262-4165-b993-2ae31df84deb	Kuningan	TRAIN_STATION	Jakarta	\N	-6.2287730	106.8332030	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
587f19ce-57ae-4e76-afdc-a2c56dc8bec6	Lebak Bulus Bank Syariah Indonesia	TRAIN_STATION	\N	\N	-6.2892740	106.7749350	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
ff12de1d-440f-4aab-9f44-a7dfd89fe6e3	Mangga Besar	TRAIN_STATION	Central Jakarta	\N	-6.1512040	106.8173050	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a2806273-e406-4427-8cb6-b1a6686b373d	Manggarai	TRAIN_STATION	\N	\N	-6.2086540	106.8456680	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dd966c05-4644-4717-b1dc-2fa1dca65693	Matraman	TRAIN_STATION	\N	\N	-6.1950770	106.8599830	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d174428d-cd96-4c6c-b527-abfa3a4888ed	Monas	TRAIN_STATION	Central Jakarta	\N	-6.1772560	106.8234080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
dc141599-e40f-4fd9-b87a-ba1baec1aa7a	Palmerah	TRAIN_STATION	Jalan Tentara Pelajar	\N	-6.2079200	106.7972320	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
648a61e4-0f1e-4b77-b072-23d1a9d64d71	Pancoran	TRAIN_STATION	Jakarta	\N	-6.2421410	106.8385150	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
5e45310e-a866-4ca7-add5-585ccdab29f3	Pasar Minggu	TRAIN_STATION	Jalan Raya Pasar Minggu	\N	-6.2833320	106.8448560	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
fe829d06-245d-4e38-b64b-044862bd454e	Pasar Minggu Baru	TRAIN_STATION	Jalan Raya Rawajati Timur RT.8/RW.2	\N	-6.2627980	106.8517960	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b52c17f3-cad4-424c-ae17-07e0447b0980	Pasar Senen	TRAIN_STATION	DKI Jakarta	\N	-6.1744230	106.8445740	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0681950b-da5b-41b8-b1b1-1467dfcab594	Pesing	TRAIN_STATION	Jalan Daan Mogot Raya 2	\N	-6.1612520	106.7719080	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d7bcc685-1449-43d4-b747-1eacfa5c802d	Pondok Jati	TRAIN_STATION	Jalan Stasiun Pondok Jati	\N	-6.2091240	106.8623420	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
d44a1f79-7a49-4168-9fb7-513db03d49e7	Pramuka	TRAIN_STATION	\N	\N	-6.1920120	106.8707400	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
789d2f77-5c1d-4c8a-a5e8-09778cfd1ba6	Proklamasi	TRAIN_STATION	\N	\N	-6.2021160	106.8502140	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
14e1620f-4a2d-4fde-b47c-8035742902e8	Pulomas	TRAIN_STATION	\N	\N	-6.1773100	106.8933930	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b4903759-c775-4450-83ca-bd3077175324	Rasuna Said	TRAIN_STATION	Jakarta	\N	-6.2216090	106.8322370	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
b0820b12-4e08-48b0-8f34-9d6eae2874b2	Rawamangun	TRAIN_STATION	\N	\N	-6.1931390	106.8825050	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
8d8421e3-380b-451b-b4b2-c78598c62d93	Sawah Besar	TRAIN_STATION	Central Jakarta	\N	-6.1605770	106.8191150	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
c3d86ff6-eee8-4b65-85e0-ff1fbb59f689	Senayan Mastercard	TRAIN_STATION	\N	\N	-6.2267340	106.8024930	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
455c8f93-911e-4692-a304-4b9eb7bd87c5	Setiabudi	TRAIN_STATION	Jakarta	\N	-6.2093220	106.8302340	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
4f7169a9-60fd-4173-8f16-58d52821e99e	Setiabudi Astra	TRAIN_STATION	Jalan Jend. Sudirman, South Jakarta	\N	-6.2090650	106.8216950	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a545a4c0-326d-4397-b23c-814332c5e127	Sudirman	TRAIN_STATION	Jalan Kendal	\N	-6.2024080	106.8234490	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
0e5b8e0a-05c5-49af-9a0d-76870e20736f	Taman Kota	TRAIN_STATION	Jalan Raya Taman Kota	\N	-6.1586270	106.7565730	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
a3456320-2726-43c7-a59a-476193044dda	Taman Mini	TRAIN_STATION	Jalan Taman Mini I, Jakarta, 13650	\N	-6.2929090	106.8805580	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
bfa49c62-b35a-4d31-8f72-73946c5b50a6	Tanah Abang	TRAIN_STATION	Jalan Jatibaru	\N	-6.1857130	106.8108940	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
25355a9d-fc60-41ae-8e80-2cf228cbb0f4	Tanjung Barat	TRAIN_STATION	Jalan Lenteng Agung Raya	\N	-6.3080410	106.8389490	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
62e0c7ac-ab60-4903-8ea5-9102a088bb64	Tebet	TRAIN_STATION	DKI Jakarta	\N	-6.2263980	106.8584390	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
cc14e203-bcbf-4f28-952c-d3425b91ed89	Thamrin	TRAIN_STATION	Jalan M.H. Thamrin, Central Jakarta	\N	-6.1833150	106.8230490	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
669a0bdb-bb5d-4dec-a7dd-4160ad37f1cc	Velodrome	TRAIN_STATION	\N	\N	-6.1921300	106.8911840	2026-11-28 19:43:00.065	2026-11-28 19:43:00.065
\.


--
-- Data for Name: friendship; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.friendship (id, requester_id, addressee_id, status, created_at, updated_at) FROM stdin;
cbaba014-1671-49b2-a5af-84216abf9a6a	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	58b2341b-679c-466e-acee-31d972055e8e	ACCEPTED	2026-11-28 19:43:00.169	2026-11-28 19:43:00.169
3559797a-f645-48fb-90cc-505f200cd2f8	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	21f8f168-6670-400a-bf5a-81fc8bd607e2	ACCEPTED	2026-11-28 19:43:00.171	2026-11-28 19:43:00.171
2da0da4d-b6c5-4caa-9f27-3ab879b83ad5	21f8f168-6670-400a-bf5a-81fc8bd607e2	58b2341b-679c-466e-acee-31d972055e8e	ACCEPTED	2026-11-28 19:43:00.172	2026-11-28 19:43:00.172
\.


--
-- Data for Name: guide; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.guide (id, title, category, content, thumbnail, created_at, updated_at) FROM stdin;
00caeafd-3729-4cdb-b9ee-6de28fb8bec6	Tips Keselamatan Saat Bepergian	SAFETY	Persiapan sebelum berangkat:\n1. Beri tahu keluarga atau teman tentang tujuan, rute, dan perkiraan jam tiba. Aktifkan fitur berbagi lokasi di ResQ ke teman yang Anda percaya.\n2. Pastikan baterai ponsel cukup. Bawa power bank bila perjalanan jauh.\n3. Simpan nomor kontak darurat di ponsel dan di ResQ.\n\nSelama di perjalanan:\n1. Utamakan jalan yang ramai dan terang, terutama malam hari.\n2. Jika memakai transportasi daring, cocokkan plat nomor, nama pengemudi, dan foto di aplikasi sebelum naik. Bagikan detail perjalanan ke orang terdekat.\n3. Duduk di tempat yang terlihat oleh orang lain bila memungkinkan. Hindari tertidur di kendaraan umum.\n4. Jaga barang berharga tetap dekat dengan badan dan jangan memamerkannya.\n5. Percayai firasat Anda. Jika merasa tidak aman, pindah ke tempat ramai, masuk ke toko atau pos penjagaan, atau hubungi orang terdekat.\n\nDalam keadaan bahaya langsung, hubungi 112 (darurat umum) atau 110 (polisi).\n\nCatatan: Panduan ini bersifat umum dan bukan pengganti arahan petugas keamanan atau petugas berwenang.	\N	2026-11-28 19:43:00.017	2026-11-28 19:43:00.017
1cec7826-c38e-4784-a1ef-2e62f6af4b36	Menghadapi Pelecehan di Tempat Umum	SAFETY	Pelecehan bukan kesalahan korban. Keselamatan Anda adalah prioritas utama.\n\nLangkah yang dapat dilakukan:\n1. Jauhi pelaku dan pindah ke area ramai atau dekat petugas (satpam, petugas stasiun, sopir, kasir).\n2. Katakan dengan tegas dan keras, misalnya "Berhenti, saya tidak nyaman." Suara yang keras dapat menarik perhatian orang di sekitar.\n3. Minta bantuan orang sekitar atau petugas secara langsung, misalnya "Tolong, orang ini mengganggu saya."\n4. Jika aman, catat ciri-ciri pelaku, lokasi, dan waktu kejadian. Foto atau rekam hanya bila hal itu tidak membahayakan Anda.\n5. Hubungi teman atau keluarga dan minta ditemani.\n6. Jika ada ancaman atau Anda dalam bahaya, hubungi 110 (polisi) atau 112 (darurat umum).\n\nSetelah kejadian:\n1. Cari tempat aman dan tenangkan diri. Wajar bila Anda merasa takut, marah, atau bingung.\n2. Pertimbangkan membuat laporan, baik lewat fitur laporan di ResQ maupun ke pihak berwenang. Lihat panduan "Langkah Dasar Melapor Jika Menjadi Korban Kejahatan atau Pelecehan".\n3. Bicarakan pengalaman Anda dengan orang yang dipercaya. Cari pendampingan profesional bila diperlukan.\n\nCatatan: Panduan ini bukan pengganti petugas berwenang maupun pendamping hukum atau psikologis profesional.	\N	2026-11-28 19:43:00.019	2026-11-28 19:43:00.019
b31046df-22bd-444f-a6cc-30ebdc244ad0	Pertolongan Pertama pada Luka dan Perdarahan	FIRST_AID	Sebelum menolong, pastikan lokasi aman bagi Anda dan korban. Cuci tangan atau pakai sarung tangan bila tersedia.\n\nLuka ringan (lecet, sayatan kecil):\n1. Bersihkan luka dengan air mengalir yang bersih.\n2. Bersihkan kotoran di sekitar luka dengan lembut. Jangan menggosok keras.\n3. Tutup dengan perban atau kasa bersih. Ganti penutup bila basah atau kotor.\n4. Perhatikan tanda infeksi: bengkak, nyeri bertambah, kemerahan meluas, bernanah, atau demam. Bila muncul, periksakan ke tenaga medis.\n\nPerdarahan hebat:\n1. Hubungi 118 (ambulans) atau 112 (darurat umum) segera.\n2. Tekan langsung pada luka dengan kain bersih atau kasa. Tahan tekanan terus-menerus.\n3. Jika kain basah oleh darah, tambahkan kain di atasnya. Jangan melepas kain pertama.\n4. Bila luka di lengan atau tungkai, tinggikan bagian tersebut lebih tinggi dari jantung selama tidak ada dugaan patah tulang.\n5. Baringkan korban dan jaga agar tetap hangat. Pantau kesadaran dan pernapasannya sampai bantuan tiba.\n\nJangan:\n- Mencabut benda yang tertancap di luka. Stabilkan benda tersebut dan tekan di sekitarnya.\n- Memberi obat atau ramuan yang tidak jelas pada luka terbuka.\n\nCatatan: Panduan ini bukan pengganti petugas medis profesional. Luka dalam, luka besar, atau luka akibat gigitan hewan sebaiknya segera diperiksakan.	\N	2026-11-28 19:43:00.02	2026-11-28 19:43:00.02
086e1f57-b74f-4f36-a7ae-1fbdd9b21c6c	Pertolongan Pertama pada Orang Pingsan	FIRST_AID	1. Pastikan lokasi aman. Panggil nama korban dan tepuk bahunya dengan lembut untuk melihat apakah ada respons.\n2. Jika tidak merespons, minta orang lain menghubungi 118 (ambulans) atau 112 (darurat umum). Bila sendirian, hubungi sendiri.\n3. Periksa pernapasan selama kurang lebih 10 detik: lihat gerakan dada, dengarkan, dan rasakan udara dari hidung atau mulut.\n4. Jika bernapas normal: baringkan korban telentang di tempat datar. Bila tidak ada dugaan cedera kepala, leher, atau tulang belakang, angkat kedua kaki sekitar 30 cm. Longgarkan pakaian yang ketat.\n5. Jika korban muntah atau perlu dijaga jalan napasnya dan tidak ada dugaan cedera tulang belakang, miringkan ke satu sisi (posisi pemulihan).\n6. Jika tidak bernapas atau napas tidak normal (hanya megap-megap), segera lakukan panduan "Bantuan Hidup Dasar (CPR) untuk Dewasa".\n7. Setelah sadar, minta korban tetap berbaring beberapa saat. Bantu duduk perlahan dan beri minum bila sudah sepenuhnya sadar.\n\nSegera cari bantuan medis bila: pingsan lama, terjadi setelah benturan kepala, disertai nyeri dada, sesak, kejang, atau korban sedang hamil.\n\nJangan: memberi makanan atau minuman saat korban belum sadar, menampar wajah korban, atau mendudukkan korban secara paksa.\n\nCatatan: Panduan ini bukan pengganti petugas medis profesional.	\N	2026-11-28 19:43:00.021	2026-11-28 19:43:00.021
3cef5dc7-4257-4bb5-9ac2-4e870da56b04	Bantuan Hidup Dasar (CPR) untuk Dewasa	FIRST_AID	Gunakan langkah ini bila korban dewasa tidak merespons dan tidak bernapas atau napasnya tidak normal.\n\n1. Pastikan lokasi aman. Cek respons dengan memanggil dan menepuk bahu korban.\n2. Minta orang di sekitar menghubungi 118 (ambulans) atau 112 (darurat umum) dan mencari alat AED bila ada. Bila sendirian, hubungi dengan mode pengeras suara agar kedua tangan tetap bebas.\n3. Baringkan korban telentang pada permukaan yang keras dan datar.\n4. Letakkan tumit satu tangan di tengah dada (setengah bagian bawah tulang dada), tangan lain di atasnya, lengan lurus.\n5. Tekan dada dengan kuat dan cepat: kira-kira sedalam 5 sampai 6 cm, dengan kecepatan kira-kira 100 sampai 120 kali per menit. Biarkan dada kembali naik penuh di antara tekanan.\n6. Jika Anda belum terlatih memberikan napas bantuan, lakukan kompresi dada saja tanpa henti sampai bantuan datang.\n7. Jika Anda terlatih, berikan 2 napas bantuan setelah setiap 30 kali kompresi.\n8. Jika ada AED, nyalakan dan ikuti petunjuk suara dari alat.\n9. Lanjutkan sampai korban bergerak atau bernapas normal, petugas medis mengambil alih, atau Anda terlalu lelah untuk melanjutkan. Bila ada penolong lain, bergantian setiap sekitar 2 menit.\n\nCatatan: CPR untuk bayi dan anak memiliki teknik berbeda. Untuk kasus tersebut segera hubungi 118 dan ikuti arahan petugas. Disarankan mengikuti pelatihan resmi.\n\nCatatan: Panduan ini bukan pengganti pelatihan maupun petugas medis profesional.	\N	2026-11-28 19:43:00.022	2026-11-28 19:43:00.022
793020ce-be2d-4a69-99a9-620beb47aa55	Menyiapkan Tas Siaga dan Rencana Darurat	EMERGENCY	Persiapan yang baik membantu Anda bergerak cepat saat keadaan darurat.\n\nIsi tas siaga (sesuaikan dengan kebutuhan keluarga):\n1. Air minum dan makanan tahan lama untuk beberapa hari.\n2. Obat pribadi, kotak P3K, masker, dan alat kebersihan dasar.\n3. Senter, baterai cadangan, power bank, dan radio kecil bila ada.\n4. Salinan dokumen penting (identitas, kartu keluarga, asuransi) dalam wadah kedap air.\n5. Uang tunai secukupnya, pakaian ganti, dan selimut tipis.\n6. Daftar kontak darurat yang ditulis di kertas, bukan hanya di ponsel.\n\nRencana darurat keluarga:\n1. Tentukan titik kumpul di dekat rumah dan titik kumpul cadangan di luar lingkungan.\n2. Kenali jalur evakuasi dan letak alat pemadam api atau kotak P3K di rumah atau kantor.\n3. Sepakati siapa yang menghubungi siapa. Pastikan semua anggota keluarga hafal nomor darurat: 112, 110, 118, dan 113.\n4. Perbarui kontak darurat di ResQ secara berkala.\n5. Periksa isi tas siaga secara berkala dan ganti barang yang kedaluwarsa.\n\nCatatan: Panduan ini bersifat umum dan bukan pengganti arahan petugas penanggulangan bencana.	\N	2026-11-28 19:43:00.028	2026-11-28 19:43:00.028
594c0b2f-e1e0-43bd-adae-46c451aaa0db	Pertolongan Pertama pada Tersedak	FIRST_AID	Tanda tersedak berat: korban tidak dapat bicara, batuk, atau bernapas; memegang leher; wajah tampak biru atau pucat.\n\nJika korban dewasa atau anak besar masih dapat batuk kuat:\n1. Dorong korban untuk terus batuk. Jangan menepuk punggung atau memberi minum.\n\nJika korban tidak dapat batuk, bicara, atau bernapas:\n1. Minta orang lain menghubungi 118 (ambulans) atau 112 (darurat umum).\n2. Berdiri di samping dan sedikit di belakang korban. Condongkan tubuh korban ke depan, lalu beri hingga 5 pukulan tegas di antara tulang belikat dengan pangkal telapak tangan.\n3. Jika belum berhasil, berdiri di belakang korban, lingkarkan kedua lengan di pinggangnya. Kepalkan satu tangan di atas pusar dan di bawah tulang dada, genggam dengan tangan lain, lalu hentakkan ke arah dalam dan atas, hingga 5 kali.\n4. Ulangi 5 pukulan punggung dan 5 hentakan perut bergantian sampai benda keluar atau korban bisa bernapas atau batuk.\n5. Jika korban tidak sadar dan tidak bernapas, baringkan dan lakukan panduan "Bantuan Hidup Dasar (CPR) untuk Dewasa".\n\nKhusus ibu hamil atau korban yang sangat gemuk: hentakan dilakukan di dada, bukan di perut.\nKhusus bayi: tekniknya berbeda. Segera hubungi 118 dan ikuti arahan petugas. Disarankan mengikuti pelatihan resmi.\n\nSetelah benda keluar, tetap periksakan korban ke tenaga medis, terutama bila ada hentakan perut.\n\nCatatan: Panduan ini bukan pengganti petugas medis profesional.	\N	2026-11-28 19:43:00.023	2026-11-28 19:43:00.023
ab2a7ed9-afa8-4847-b0c1-d2485104cd07	Apa yang Dilakukan Saat Gempa Bumi	DISASTER	Saat gempa terjadi, ingat tiga langkah: merunduk, berlindung, dan bertahan.\n\nJika berada di dalam ruangan:\n1. Merunduklah. Berlindung di bawah meja yang kokoh, atau lindungi kepala dan leher dengan lengan di sudut ruangan yang jauh dari jendela.\n2. Bertahan sampai guncangan berhenti. Jauhi kaca, lemari tinggi, lampu gantung, dan benda yang mudah jatuh.\n3. Jangan berlari keluar saat guncangan masih terasa dan jangan memakai lift.\n\nJika berada di luar ruangan:\n1. Menjauhlah dari gedung, tiang, kabel listrik, dan pohon besar. Menuju lapangan terbuka.\n2. Lindungi kepala dengan tas atau lengan.\n\nJika sedang mengemudi:\n1. Menepi di tempat aman, jauh dari jembatan, jalan layang, dan tiang listrik. Tetap di dalam kendaraan sampai guncangan berhenti.\n\nSetelah guncangan berhenti:\n1. Periksa diri sendiri dan orang di sekitar. Beri pertolongan pertama bila perlu.\n2. Keluar dengan hati-hati lewat tangga, waspada gempa susulan.\n3. Matikan listrik dan gas bila aman. Jangan menyalakan api bila tercium bau gas.\n4. Jika berada di daerah pantai dan guncangan kuat atau lama, segera menuju tempat yang lebih tinggi tanpa menunggu peringatan resmi.\n5. Ikuti informasi dan arahan dari petugas berwenang. Gunakan ponsel seperlunya agar jaringan tidak penuh.\n6. Dalam keadaan darurat, hubungi 112 (darurat umum), 118 (ambulans), atau 113 (pemadam kebakaran).\n\nCatatan: Panduan ini bersifat umum dan bukan pengganti arahan petugas penanggulangan bencana.	\N	2026-11-28 19:43:00.025	2026-11-28 19:43:00.025
ff291fa2-3a64-4802-9dc0-8e06befe5828	Evakuasi Saat Kebakaran	DISASTER	Jika melihat api atau asap:\n1. Beri tahu orang di sekitar dan aktifkan alarm kebakaran bila ada.\n2. Segera hubungi 113 (pemadam kebakaran) atau 112 (darurat umum) dari tempat yang aman. Sebutkan alamat, jenis bangunan, dan apakah ada orang terjebak.\n3. Jika api kecil dan Anda tahu cara memakai alat pemadam api ringan (APAR), serta jalur keluar tetap di belakang Anda, Anda boleh mencoba memadamkannya. Bila ragu, jangan, langsung evakuasi.\n\nSaat evakuasi:\n1. Segera keluar lewat jalur evakuasi dan tangga darurat. Jangan memakai lift.\n2. Jangan kembali masuk untuk mengambil barang.\n3. Asap naik ke atas, jadi merunduklah atau merangkak. Tutup hidung dan mulut dengan kain, bila mungkin yang dibasahi.\n4. Sebelum membuka pintu, sentuh pintu dengan punggung tangan. Jika panas, jangan dibuka dan cari jalan lain.\n5. Tutup pintu di belakang Anda untuk memperlambat penyebaran api dan asap.\n6. Jika pakaian terbakar: berhenti, jatuhkan diri ke lantai, tutup wajah dengan tangan, lalu berguling sampai api padam.\n\nJika terjebak di dalam ruangan:\n1. Tutup pintu dan sumbat celah bawah pintu dengan kain basah.\n2. Menuju jendela, beri tanda dengan kain atau lampu ponsel, dan hubungi 113 untuk memberi tahu posisi Anda.\n\nSetelah berhasil keluar, berkumpul di titik kumpul dan jangan masuk kembali sebelum petugas menyatakan aman.\n\nCatatan: Panduan ini bersifat umum dan bukan pengganti arahan petugas pemadam kebakaran.	\N	2026-11-28 19:43:00.026	2026-11-28 19:43:00.026
6b8d4aa6-fadf-4d64-b258-ecb5cd5a0f9c	Keselamatan Saat Banjir	DISASTER	Sebelum banjir:\n1. Pantau informasi cuaca dan peringatan resmi dari pihak berwenang.\n2. Simpan dokumen penting dalam wadah kedap air dan siapkan tas siaga.\n3. Ketahui jalur dan lokasi evakuasi terdekat.\n\nSaat banjir:\n1. Pindah ke tempat yang lebih tinggi sejak dini, jangan menunggu air meninggi.\n2. Matikan listrik dari sumber utama bila aman dilakukan, dan jangan menyentuh peralatan listrik dalam keadaan basah.\n3. Jangan berjalan atau berkendara melewati genangan yang deras atau tidak diketahui kedalamannya. Air yang dangkal pun dapat menyeret orang dan kendaraan.\n4. Jauhi kabel listrik yang jatuh atau terendam.\n5. Dahulukan anak-anak, lansia, dan orang yang membutuhkan bantuan.\n6. Dalam keadaan darurat, hubungi 112 (darurat umum) atau 118 (ambulans).\n\nSetelah banjir:\n1. Kembali hanya setelah pihak berwenang menyatakan aman.\n2. Jangan mengonsumsi makanan atau air yang terkena banjir. Gunakan air bersih yang aman.\n3. Periksa kelistrikan sebelum menyalakan kembali. Bila ragu, minta bantuan teknisi.\n4. Bersihkan luka yang terkena air banjir dan periksakan ke tenaga medis bila perlu.\n\nCatatan: Panduan ini bersifat umum dan bukan pengganti arahan petugas penanggulangan bencana.	\N	2026-11-28 19:43:00.026	2026-11-28 19:43:00.026
eeef3ec4-7059-4477-a071-2b1e1acf6d67	Cara Menghubungi Layanan Darurat dengan Efektif	EMERGENCY	Nomor darurat yang digunakan di ResQ:\n- 112: darurat umum\n- 110: polisi\n- 118: ambulans\n- 113: pemadam kebakaran\n\nSaat menelepon:\n1. Tetap tenang dan bicara dengan jelas.\n2. Sebutkan lokasi sedetail mungkin: alamat, nama jalan atau gedung, patokan terdekat. Bila memakai ponsel, bagikan lokasi Anda bila diminta.\n3. Jelaskan kejadiannya secara singkat: apa yang terjadi, berapa orang terlibat, dan apakah ada korban luka.\n4. Sebutkan nama dan nomor yang dapat dihubungi kembali.\n5. Jawab pertanyaan petugas dan ikuti arahannya. Jangan menutup telepon sebelum petugas mengatakan boleh.\n6. Jika memungkinkan, minta orang lain menunggu di jalan masuk untuk mengarahkan petugas.\n\nHal yang perlu diperhatikan:\n- Hubungi nomor darurat hanya untuk keadaan darurat yang sebenarnya.\n- Jika tidak yakin nomor mana yang tepat, hubungi 112.\n- Bila tidak aman untuk bicara, hubungi dari tempat yang aman atau minta bantuan orang di sekitar.\n\nCatatan: Panduan ini bukan pengganti arahan resmi petugas layanan darurat.	\N	2026-11-28 19:43:00.027	2026-11-28 19:43:00.027
29f366bd-d407-40b9-83b4-108d0ecd4982	Langkah Dasar Melapor Jika Menjadi Korban Kejahatan atau Pelecehan	LEGAL	Anda berhak mencari bantuan. Menjadi korban bukan kesalahan Anda.\n\n1. Utamakan keselamatan. Pindah ke tempat aman. Jika masih dalam bahaya, hubungi 110 (polisi) atau 112 (darurat umum).\n2. Bila terluka, cari pertolongan medis lebih dulu (118 untuk ambulans). Pemeriksaan medis juga dapat membantu mendokumentasikan cedera. Tanyakan kepada petugas atau tenaga medis mengenai prosedur pemeriksaan yang diperlukan.\n3. Amankan bukti sebelum dihapus atau diubah. Lihat panduan "Menyimpan dan Mengamankan Bukti".\n4. Tulis kronologi sedini mungkin: kapan, di mana, apa yang terjadi, ciri pelaku, dan siapa saja saksi.\n5. Datangi kantor polisi terdekat untuk membuat laporan. Anda boleh membawa teman atau keluarga sebagai pendamping.\n6. Bawa kartu identitas dan bukti yang Anda miliki. Ceritakan kejadian secara runtut dan jujur.\n7. Minta tanda terima atau bukti laporan, dan catat nama petugas serta nomor laporan untuk tindak lanjut.\n8. Tanyakan kepada petugas tentang tahapan proses berikutnya dan hak-hak Anda sebagai pelapor atau korban.\n9. Pertimbangkan mencari pendampingan dari lembaga bantuan hukum atau lembaga layanan bagi korban, serta dukungan psikologis.\n\nTentang laporan di aplikasi ResQ: laporan di ResQ membantu mendokumentasikan kejadian dan berbagi informasi, tetapi bukan pengganti laporan resmi kepada pihak berwenang.\n\nCatatan: Panduan ini bersifat informasi umum, bukan nasihat hukum, dan bukan pengganti penasihat hukum atau petugas berwenang. Prosedur dapat berbeda tergantung jenis kasus dan wilayah.	\N	2026-11-28 19:43:00.029	2026-11-28 19:43:00.029
249351b4-9887-4b67-8578-c8d2dec3d7cc	Menyimpan dan Mengamankan Bukti	LEGAL	Bukti yang terjaga membantu proses pelaporan. Lakukan hanya bila aman bagi Anda.\n\nYang sebaiknya dilakukan:\n1. Simpan pesan, chat, email, atau riwayat panggilan dari pelaku. Jangan dihapus. Ambil tangkapan layar yang menampilkan nama atau nomor, tanggal, dan jam.\n2. Simpan foto, video, atau rekaman suara yang berkaitan dengan kejadian dalam bentuk aslinya. Salin ke tempat penyimpanan lain sebagai cadangan.\n3. Foto cedera, kerusakan barang, atau lokasi kejadian. Ulangi beberapa hari kemudian bila memar atau luka berubah.\n4. Catat tanggal, jam, lokasi, ciri-ciri pelaku, nomor kendaraan bila ada, dan nama atau kontak saksi.\n5. Simpan barang yang berkaitan dengan kejadian (misalnya pakaian atau benda yang disentuh pelaku) dalam kantong bersih atau kertas dan jangan dicuci. Tanyakan kepada petugas apakah barang tersebut diperlukan.\n6. Simpan bukti medis seperti catatan dokter, resep, dan kuitansi.\n7. Catat nomor laporan, nama petugas, dan tanggal setiap kali Anda berhubungan dengan pihak berwenang.\n\nYang sebaiknya dihindari:\n- Menghadapi atau mengancam pelaku sendirian.\n- Mengedit atau memotong foto, video, atau pesan asli. Simpan salinan asli.\n- Menyebarkan bukti secara luas di media sosial sebelum berkonsultasi, karena dapat memengaruhi keselamatan dan proses hukum Anda.\n\nCatatan: Panduan ini bersifat informasi umum, bukan nasihat hukum, dan bukan pengganti penasihat hukum atau petugas berwenang.	\N	2026-11-28 19:43:00.029	2026-11-28 19:43:00.029
\.


--
-- Data for Name: incident_report; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.incident_report (id, user_id, category, title, description, latitude, longitude, created_at, updated_at, is_anonymous, status, status_note) FROM stdin;
680c7706-c8ef-455a-a9bc-6807a4ecb877	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	CRIME	Copet di peron Stasiun Tanah Abang	Dompet penumpang diambil saat kereta tiba di jam sibuk sore.	-6.1852000	106.8104000	2026-11-26 16:43:00.139	2026-11-28 19:43:00.146	f	FORWARDED	Diteruskan ke Polsek Metro Tanah Abang.
b47d2b49-16a4-4c17-92c6-ca62cd0741eb	58b2341b-679c-466e-acee-31d972055e8e	HARASSMENT	Pelecehan verbal di jembatan penyeberangan Tanah Abang	Sekelompok orang menggoda dan mengikuti pejalan kaki perempuan di JPO.	-6.1858000	106.8111000	2026-11-27 14:43:00.139	2026-11-28 19:43:00.148	t	IN_REVIEW	\N
dc5f8e85-abea-4631-902e-1043a4ee156d	21f8f168-6670-400a-bf5a-81fc8bd607e2	SUSPICIOUS	Orang mencurigakan mengamati motor parkir	Dua orang mondar-mandir memeriksa kunci motor di parkiran pasar.	-6.1845000	106.8095000	2026-11-28 13:43:00.139	2026-11-28 19:43:00.148	f	SUBMITTED	\N
26a17c52-9213-44f9-ad05-e922a4c5b5cb	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	ACCIDENT	Tabrakan motor dan bajaj di Jl. Jati Baru	Pengendara motor terluka ringan, lalu lintas tersendat.	-6.1861000	106.8118000	2026-11-19 18:43:00.139	2026-11-28 19:43:00.149	f	RESOLVED	Korban sudah ditangani, jalan kembali lancar.
95023255-c4f7-4895-8915-bb8458c0ac83	58b2341b-679c-466e-acee-31d972055e8e	CRIME	Jambret ponsel di depan Blok A Pasar Tanah Abang	Pelaku berboncengan motor menarik ponsel dari tangan korban.	-6.1840000	106.8090000	2026-11-24 17:43:00.139	2026-11-28 19:43:00.15	t	FORWARDED	Laporan diteruskan ke kepolisian setempat.
e6fae3e2-b090-4c93-95d4-fcb78818f7e7	21f8f168-6670-400a-bf5a-81fc8bd607e2	PUBLIC_FACILITY	Lampu JPO Tanah Abang mati	Jembatan penyeberangan gelap total pada malam hari, rawan kejahatan.	-6.1856000	106.8100000	2026-11-22 11:43:00.139	2026-11-28 19:43:00.15	f	IN_REVIEW	\N
850603f5-4ad7-4ccf-9906-8c29924b80ce	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	HARASSMENT	Penumpang perempuan diikuti hingga pintu keluar stasiun	Pria tidak dikenal terus mengikuti dari peron hingga gerbang.	-6.1849000	106.8113000	2026-11-28 17:43:00.139	2026-11-28 19:43:00.151	t	SUBMITTED	\N
f0aec0be-d4e8-468c-90de-db318dc75f4c	58b2341b-679c-466e-acee-31d972055e8e	MEDICAL	Pedagang pingsan karena kepanasan	Pedagang lansia pingsan di trotoar, butuh bantuan medis.	-6.1863000	106.8097000	2026-11-16 15:43:00.139	2026-11-28 19:43:00.152	f	RESOLVED	Dibawa ke puskesmas terdekat.
1e7e29c6-9cb0-4cf4-a10e-30cc4fcb70c8	21f8f168-6670-400a-bf5a-81fc8bd607e2	CRIME	Percobaan pencurian di angkot jurusan Tanah Abang	Penumpang memergoki tangan orang lain di tasnya.	-6.1838000	106.8106000	2026-11-25 12:43:00.139	2026-11-28 19:43:00.152	f	SUBMITTED	\N
ebf929c2-c6fd-4f1f-830b-2020be9d85ef	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	OTHER	Kerumunan padat menutup trotoar Jl. KH Mas Mansyur	Pejalan kaki terpaksa turun ke badan jalan.	-6.1866000	106.8086000	2026-11-13 19:43:00.139	2026-11-28 19:43:00.153	f	IN_REVIEW	\N
63bcd709-6ed9-4cb6-bbbb-1cff1401fe29	58b2341b-679c-466e-acee-31d972055e8e	HARASSMENT	Catcalling di halte TransJakarta Blok M	Pengguna halte perempuan disiuli dan dikomentari berulang kali.	-6.2446000	106.8004000	2026-11-27 10:43:00.139	2026-11-28 19:43:00.153	t	FORWARDED	Diteruskan ke petugas keamanan TransJakarta.
a16694ff-e2db-4117-be64-27bf6e82d8b5	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	SUSPICIOUS	Pria membawa senjata tajam di area Blok M Square	Terlihat menyelipkan pisau di pinggang dan berjalan ke parkiran.	-6.2452000	106.7996000	2026-11-26 18:43:00.139	2026-11-28 19:43:00.154	f	IN_REVIEW	\N
70819651-4978-4bf8-8500-b4a1b07116ac	21f8f168-6670-400a-bf5a-81fc8bd607e2	FIRE	Asap dari kios makanan di Jl. Melawai	Tabung gas bocor memicu api kecil, warga memadamkan dengan APAR.	-6.2440000	106.8011000	2026-11-20 16:43:00.139	2026-11-28 19:43:00.154	f	RESOLVED	Api padam, tidak ada korban.
cd2292de-e5b4-42a3-8ee2-aef9989d713d	58b2341b-679c-466e-acee-31d972055e8e	CRIME	Pencurian helm di parkiran Blok M	Beberapa helm hilang dari motor yang diparkir sore hari.	-6.2458000	106.8008000	2026-11-23 13:43:00.139	2026-11-28 19:43:00.155	f	SUBMITTED	\N
25ca163d-1bc5-462e-993a-6b4e3fc9588c	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	PUBLIC_FACILITY	Trotoar berlubang dekat Terminal Blok M	Lubang besar tanpa penanda membahayakan pejalan kaki dan difabel.	-6.2443000	106.7991000	2026-11-17 17:43:00.139	2026-11-28 19:43:00.155	f	FORWARDED	Diteruskan ke Suku Dinas Bina Marga Jakarta Selatan.
2c82e865-5ac4-465a-983c-aa5e494ca02a	21f8f168-6670-400a-bf5a-81fc8bd607e2	ACCIDENT	Motor tergelincir di Jl. Margonda Raya	Jalan licin setelah hujan, pengendara jatuh di dekat halte UI.	-6.3702000	106.8310000	2026-11-21 14:43:00.139	2026-11-28 19:43:00.156	f	RESOLVED	Pengendara sudah dibantu warga.
6d75f55d-0071-4e03-ba75-43c038753587	58b2341b-679c-466e-acee-31d972055e8e	HARASSMENT	Pelecehan di dalam angkot Margonda	Penumpang pria duduk terlalu dekat dan menyentuh penumpang lain.	-6.3695000	106.8302000	2026-11-25 15:43:00.139	2026-11-28 19:43:00.156	t	IN_REVIEW	\N
5bbced94-604a-4083-a436-69e423d75d53	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	DISASTER	Genangan banjir di underpass Grogol	Air setinggi lutut, kendaraan kecil tidak bisa lewat.	-6.1667000	106.7900000	2026-11-24 18:43:00.139	2026-11-28 19:43:00.157	f	FORWARDED	Diteruskan ke BPBD DKI Jakarta.
746a1440-cbb1-4052-bd10-08eb638ea02e	21f8f168-6670-400a-bf5a-81fc8bd607e2	FIRE	Kebakaran rumah di permukiman padat Tambora	Api membesar cepat, warga mengevakuasi diri.	-6.1450000	106.8050000	2026-11-10 17:43:00.139	2026-11-28 19:43:00.157	f	RESOLVED	Ditangani Damkar Jakarta Barat.
43416f8a-bc11-4ac7-9ab0-cf7a45ffee14	58b2341b-679c-466e-acee-31d972055e8e	MEDICAL	Lansia sesak napas di Stasiun Tangerang	Penumpang lansia butuh oksigen, petugas stasiun membantu.	-6.1780000	106.6300000	2026-11-27 19:43:00.139	2026-11-28 19:43:00.158	f	SUBMITTED	\N
afd38d16-8043-49e1-986a-a4696d05a25b	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	CRIME	Begal motor di Jl. Ahmad Yani Bekasi	Pengendara dihadang dua orang di jalan sepi dini hari.	-6.2383000	106.9956000	2026-11-22 16:43:00.139	2026-11-28 19:43:00.158	t	IN_REVIEW	\N
3d9b3f27-34a5-4796-bf25-65da4f61b13a	21f8f168-6670-400a-bf5a-81fc8bd607e2	DISASTER	Pohon tumbang menutup jalan di Kemang	Pohon besar roboh setelah angin kencang, satu lajur tertutup.	-6.2610000	106.8130000	2026-11-28 09:43:00.139	2026-11-28 19:43:00.159	f	SUBMITTED	\N
\.


--
-- Data for Name: notification; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.notification (id, user_id, sender_id, type, title, message, is_read, created_at) FROM stdin;
\.


--
-- Data for Name: refresh_token; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.refresh_token (id, user_id, token, expires_at, created_at) FROM stdin;
\.


--
-- Data for Name: report_comment; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.report_comment (id, report_id, user_id, content, created_at) FROM stdin;
898d5dac-be99-47b2-b054-bf5a8a8c4774	680c7706-c8ef-455a-a9bc-6807a4ecb877	58b2341b-679c-466e-acee-31d972055e8e	Saya juga pernah hampir kecopetan di peron yang sama. Hati-hati jam 5 sore.	2026-11-26 17:13:00.139
7276bd33-0b4c-4713-84ef-25fb47c288af	680c7706-c8ef-455a-a9bc-6807a4ecb877	21f8f168-6670-400a-bf5a-81fc8bd607e2	Sebaiknya tas dipakai di depan saat naik kereta.	2026-11-26 17:43:00.139
4b260b54-711c-4c0f-becb-d9e0df82ac5c	b47d2b49-16a4-4c17-92c6-ca62cd0741eb	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	Semoga ada petugas berjaga di JPO malam hari.	2026-11-27 16:13:00.139
12f35e24-d3ed-4856-8ce6-c1b6cbe38b8f	e6fae3e2-b090-4c93-95d4-fcb78818f7e7	58b2341b-679c-466e-acee-31d972055e8e	Masih mati sampai semalam, tolong segera diperbaiki.	2026-11-22 13:43:00.139
cdc87196-4f2d-499d-978a-2027ed9dd19b	63bcd709-6ed9-4cb6-bbbb-1cff1401fe29	21f8f168-6670-400a-bf5a-81fc8bd607e2	Bisa lapor ke petugas halte, mereka biasanya cepat tanggap.	2026-11-27 13:13:00.139
d56b2afc-b940-40d3-aedb-15d1609e142e	5bbced94-604a-4083-a436-69e423d75d53	21f8f168-6670-400a-bf5a-81fc8bd607e2	Lewat Jl. Kyai Tapa saja, lebih aman.	2026-11-24 21:43:00.139
7c4d0499-a327-417a-a883-ba836bea7a18	afd38d16-8043-49e1-986a-a4696d05a25b	58b2341b-679c-466e-acee-31d972055e8e	Terima kasih infonya, saya biasa lewat sini pulang kerja.	2026-11-22 20:13:00.139
\.


--
-- Data for Name: report_like; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.report_like (id, report_id, user_id, created_at) FROM stdin;
0b9d5eaa-dbab-4ec2-aaef-eac578c4f8b4	680c7706-c8ef-455a-a9bc-6807a4ecb877	58b2341b-679c-466e-acee-31d972055e8e	2026-11-28 19:43:00.173
a0bfea0b-c5ba-48bc-857b-3e050c4a86ba	680c7706-c8ef-455a-a9bc-6807a4ecb877	21f8f168-6670-400a-bf5a-81fc8bd607e2	2026-11-28 19:43:00.173
790a5340-1f9a-4d4a-bfe3-1d585a39e7ef	b47d2b49-16a4-4c17-92c6-ca62cd0741eb	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	2026-11-28 19:43:00.173
97c08b0a-e109-47af-bbca-4c46ed4bd990	b47d2b49-16a4-4c17-92c6-ca62cd0741eb	21f8f168-6670-400a-bf5a-81fc8bd607e2	2026-11-28 19:43:00.173
c0988181-37f2-44f9-86e3-e11cc7e45603	e6fae3e2-b090-4c93-95d4-fcb78818f7e7	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	2026-11-28 19:43:00.173
fd473dcb-a7fa-4dc3-aab3-d560cb5d86fa	e6fae3e2-b090-4c93-95d4-fcb78818f7e7	58b2341b-679c-466e-acee-31d972055e8e	2026-11-28 19:43:00.173
6acd77d9-9155-4bdd-a864-53176c986cb0	63bcd709-6ed9-4cb6-bbbb-1cff1401fe29	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	2026-11-28 19:43:00.173
84d2f318-3946-4b2c-bd6a-6de387989db6	63bcd709-6ed9-4cb6-bbbb-1cff1401fe29	21f8f168-6670-400a-bf5a-81fc8bd607e2	2026-11-28 19:43:00.173
a191ac0b-b83d-40fe-82a3-492f3bddefe3	a16694ff-e2db-4117-be64-27bf6e82d8b5	58b2341b-679c-466e-acee-31d972055e8e	2026-11-28 19:43:00.173
c4ba195b-aa18-429e-b8bc-582aa5ced89b	5bbced94-604a-4083-a436-69e423d75d53	58b2341b-679c-466e-acee-31d972055e8e	2026-11-28 19:43:00.173
9b44de01-28fd-416f-9bef-02531413a905	5bbced94-604a-4083-a436-69e423d75d53	21f8f168-6670-400a-bf5a-81fc8bd607e2	2026-11-28 19:43:00.173
78caa2db-c6f6-482b-929d-bfe848d43c8a	afd38d16-8043-49e1-986a-a4696d05a25b	21f8f168-6670-400a-bf5a-81fc8bd607e2	2026-11-28 19:43:00.173
\.


--
-- Data for Name: report_media; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.report_media (id, report_id, media_url, media_type, created_at) FROM stdin;
\.


--
-- Data for Name: sharing_session; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.sharing_session (id, owner_id, viewer_id, is_active, started_at, ended_at, destination_latitude, destination_longitude, destination_name, expires_at) FROM stdin;
\.


--
-- Data for Name: sos_alert; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public.sos_alert (id, user_id, category, status, latitude, longitude, message, created_at, resolved_at) FROM stdin;
37a486b1-6bd4-4f16-aa90-13c3edea8056	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	POLICE	RESOLVED	-6.1850000	106.8105000	Diikuti orang tidak dikenal di Tanah Abang.	2026-11-18 17:43:00.139	2026-11-18 18:08:00.139
4984686c-a8fe-44ec-8d98-239301064f06	46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	MEDICAL	CANCELLED	-6.2449000	106.8001000	Tidak sengaja tertekan.	2026-11-23 18:43:00.139	2026-11-23 18:44:00.139
dd84f801-2b73-43cd-853a-06337b4ed424	58b2341b-679c-466e-acee-31d972055e8e	MEDICAL	RESOLVED	-6.3700000	106.8305000	Teman pingsan di Margonda, butuh ambulans.	2026-11-25 13:43:00.139	2026-11-25 14:23:00.139
adc9cd95-67ca-4540-8a94-2a80efdcf06e	58b2341b-679c-466e-acee-31d972055e8e	FIRE	RESOLVED	-6.1450000	106.8052000	Kebakaran dekat rumah, Tambora.	2026-11-10 17:43:00.139	2026-11-10 18:43:00.139
53563059-97f9-46eb-a115-95dbefaf438e	21f8f168-6670-400a-bf5a-81fc8bd607e2	POLICE	CANCELLED	-6.2383000	106.9950000	\N	2026-11-22 16:43:00.139	2026-11-22 16:46:00.139
e96f1bd5-a23a-4c7f-ab92-0391a9d7acb8	21f8f168-6670-400a-bf5a-81fc8bd607e2	POLICE	ACTIVE	-6.2612000	106.8128000	Merasa diikuti di Kemang, mohon pantau lokasi saya.	2026-11-28 19:43:00.139	\N
\.


--
-- Data for Name: user; Type: TABLE DATA; Schema: public; Owner: -
--

COPY public."user" (id, full_name, username, email, phone_number, password, profile_picture, role, is_verified, last_latitude, last_longitude, created_at, updated_at, location_updated_at) FROM stdin;
df9b560d-ee8b-4f8a-a7da-e6f97d5289bc	ResQ Admin	admin	admin@example.com	+628000000001	$2b$10$LDZEGC6Bc07HQEcymlppm.vn7521x65GMTLQ4VRRmF3mypbBJQCvG	\N	ADMIN	t	\N	\N	2026-11-28 19:43:00.011	2026-11-28 19:43:00.011	\N
46cac59a-04d7-4baf-b0b2-5f84a4c1fd21	Demo User 1	demo_user1	demo.user1@example.com	+628111000001	$2b$10$CyjEDc0NCqoem56plKkWzedCq3AqVUCI6nkWdrT37LW84BZJ8gOmW	\N	USER	t	\N	\N	2026-11-28 19:43:00.137	2026-11-28 19:43:00.137	\N
58b2341b-679c-466e-acee-31d972055e8e	Demo User 2	demo_user2	demo.user2@example.com	+628111000002	$2b$10$CyjEDc0NCqoem56plKkWzedCq3AqVUCI6nkWdrT37LW84BZJ8gOmW	\N	USER	t	\N	\N	2026-11-28 19:43:00.138	2026-11-28 19:43:00.138	\N
21f8f168-6670-400a-bf5a-81fc8bd607e2	Demo User 3	demo_user3	demo.user3@example.com	+628111000003	$2b$10$CyjEDc0NCqoem56plKkWzedCq3AqVUCI6nkWdrT37LW84BZJ8gOmW	\N	USER	t	\N	\N	2026-11-28 19:43:00.14	2026-11-28 19:43:00.14	\N
\.


--
-- Name: _prisma_migrations _prisma_migrations_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public._prisma_migrations
    ADD CONSTRAINT _prisma_migrations_pkey PRIMARY KEY (id);


--
-- Name: emergency_contact emergency_contact_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.emergency_contact
    ADD CONSTRAINT emergency_contact_pkey PRIMARY KEY (id);


--
-- Name: facility facility_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.facility
    ADD CONSTRAINT facility_pkey PRIMARY KEY (id);


--
-- Name: friendship friendship_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.friendship
    ADD CONSTRAINT friendship_pkey PRIMARY KEY (id);


--
-- Name: guide guide_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.guide
    ADD CONSTRAINT guide_pkey PRIMARY KEY (id);


--
-- Name: incident_report incident_report_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.incident_report
    ADD CONSTRAINT incident_report_pkey PRIMARY KEY (id);


--
-- Name: notification notification_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notification
    ADD CONSTRAINT notification_pkey PRIMARY KEY (id);


--
-- Name: refresh_token refresh_token_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.refresh_token
    ADD CONSTRAINT refresh_token_pkey PRIMARY KEY (id);


--
-- Name: report_comment report_comment_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.report_comment
    ADD CONSTRAINT report_comment_pkey PRIMARY KEY (id);


--
-- Name: report_like report_like_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.report_like
    ADD CONSTRAINT report_like_pkey PRIMARY KEY (id);


--
-- Name: report_media report_media_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.report_media
    ADD CONSTRAINT report_media_pkey PRIMARY KEY (id);


--
-- Name: sharing_session sharing_session_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sharing_session
    ADD CONSTRAINT sharing_session_pkey PRIMARY KEY (id);


--
-- Name: sos_alert sos_alert_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sos_alert
    ADD CONSTRAINT sos_alert_pkey PRIMARY KEY (id);


--
-- Name: user user_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public."user"
    ADD CONSTRAINT user_pkey PRIMARY KEY (id);


--
-- Name: emergency_contact_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX emergency_contact_user_id_idx ON public.emergency_contact USING btree (user_id);


--
-- Name: facility_latitude_longitude_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX facility_latitude_longitude_idx ON public.facility USING btree (latitude, longitude);


--
-- Name: facility_type_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX facility_type_idx ON public.facility USING btree (type);


--
-- Name: friendship_addressee_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX friendship_addressee_id_idx ON public.friendship USING btree (addressee_id);


--
-- Name: friendship_requester_id_addressee_id_key; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX friendship_requester_id_addressee_id_key ON public.friendship USING btree (requester_id, addressee_id);


--
-- Name: friendship_requester_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX friendship_requester_id_idx ON public.friendship USING btree (requester_id);


--
-- Name: incident_report_category_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX incident_report_category_idx ON public.incident_report USING btree (category);


--
-- Name: incident_report_created_at_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX incident_report_created_at_idx ON public.incident_report USING btree (created_at);


--
-- Name: incident_report_latitude_longitude_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX incident_report_latitude_longitude_idx ON public.incident_report USING btree (latitude, longitude);


--
-- Name: incident_report_status_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX incident_report_status_idx ON public.incident_report USING btree (status);


--
-- Name: incident_report_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX incident_report_user_id_idx ON public.incident_report USING btree (user_id);


--
-- Name: notification_sender_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX notification_sender_id_idx ON public.notification USING btree (sender_id);


--
-- Name: notification_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX notification_user_id_idx ON public.notification USING btree (user_id);


--
-- Name: refresh_token_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX refresh_token_user_id_idx ON public.refresh_token USING btree (user_id);


--
-- Name: report_comment_report_id_created_at_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX report_comment_report_id_created_at_idx ON public.report_comment USING btree (report_id, created_at);


--
-- Name: report_like_report_id_user_id_key; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX report_like_report_id_user_id_key ON public.report_like USING btree (report_id, user_id);


--
-- Name: report_like_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX report_like_user_id_idx ON public.report_like USING btree (user_id);


--
-- Name: report_media_report_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX report_media_report_id_idx ON public.report_media USING btree (report_id);


--
-- Name: sharing_session_owner_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX sharing_session_owner_id_idx ON public.sharing_session USING btree (owner_id);


--
-- Name: sharing_session_viewer_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX sharing_session_viewer_id_idx ON public.sharing_session USING btree (viewer_id);


--
-- Name: sos_alert_status_created_at_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX sos_alert_status_created_at_idx ON public.sos_alert USING btree (status, created_at);


--
-- Name: sos_alert_user_id_idx; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX sos_alert_user_id_idx ON public.sos_alert USING btree (user_id);


--
-- Name: user_email_key; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX user_email_key ON public."user" USING btree (email);


--
-- Name: user_phone_number_key; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX user_phone_number_key ON public."user" USING btree (phone_number);


--
-- Name: user_username_key; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX user_username_key ON public."user" USING btree (username);


--
-- Name: emergency_contact emergency_contact_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.emergency_contact
    ADD CONSTRAINT emergency_contact_user_id_fkey FOREIGN KEY (user_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: friendship friendship_addressee_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.friendship
    ADD CONSTRAINT friendship_addressee_id_fkey FOREIGN KEY (addressee_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: friendship friendship_requester_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.friendship
    ADD CONSTRAINT friendship_requester_id_fkey FOREIGN KEY (requester_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: incident_report incident_report_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.incident_report
    ADD CONSTRAINT incident_report_user_id_fkey FOREIGN KEY (user_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: notification notification_sender_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notification
    ADD CONSTRAINT notification_sender_id_fkey FOREIGN KEY (sender_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE SET NULL;


--
-- Name: notification notification_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notification
    ADD CONSTRAINT notification_user_id_fkey FOREIGN KEY (user_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: refresh_token refresh_token_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.refresh_token
    ADD CONSTRAINT refresh_token_user_id_fkey FOREIGN KEY (user_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: report_comment report_comment_report_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.report_comment
    ADD CONSTRAINT report_comment_report_id_fkey FOREIGN KEY (report_id) REFERENCES public.incident_report(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: report_comment report_comment_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.report_comment
    ADD CONSTRAINT report_comment_user_id_fkey FOREIGN KEY (user_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: report_like report_like_report_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.report_like
    ADD CONSTRAINT report_like_report_id_fkey FOREIGN KEY (report_id) REFERENCES public.incident_report(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: report_like report_like_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.report_like
    ADD CONSTRAINT report_like_user_id_fkey FOREIGN KEY (user_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: report_media report_media_report_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.report_media
    ADD CONSTRAINT report_media_report_id_fkey FOREIGN KEY (report_id) REFERENCES public.incident_report(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sharing_session sharing_session_owner_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sharing_session
    ADD CONSTRAINT sharing_session_owner_id_fkey FOREIGN KEY (owner_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sharing_session sharing_session_viewer_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sharing_session
    ADD CONSTRAINT sharing_session_viewer_id_fkey FOREIGN KEY (viewer_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sos_alert sos_alert_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sos_alert
    ADD CONSTRAINT sos_alert_user_id_fkey FOREIGN KEY (user_id) REFERENCES public."user"(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--


