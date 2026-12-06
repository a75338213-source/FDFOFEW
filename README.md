# RPG Mod (1단계) — Minecraft 1.21.1 / Forge 52.1.2

## 구현된 것
- 플레이어 RPG 데이터 (종족/레벨/경험치/스탯 포인트/투자 스탯) — 사망 후에도 유지
- 몬스터 처치 경험치, 레벨업(채팅 알림), 레벨당 스탯 포인트 3
- 최초 접속 시 종족 선택 GUI (서버 검증, 수인은 서버가 고양이/황소 랜덤 결정)
- 17개 종족의 기본 능력치 보너스(힘/민첩/체력/지능/정신력, 공격력/방어구/HP/이동속도) 실제 반영
- 능력치 → 마크 속성 반영 (힘→공격력, 민첩→이속, 체력→최대HP)  [임시 공식: data/Formulas.java]
- 스킬 프레임워크 (슬롯/쿨타임/서버 검증/HUD) — 키: Z, X / RPG 창: R
- 엘프: 자연 공격, 자연 버프(지능 보너스 포함), 활/석궁 추가 피해 +2
- 공통 마법 피해 계산 (data/MagicDamage.java)
- 명령어: /race <id> (OP, 테스트용), /rpg stats, /rpg effint, /rpg addxp <n> (OP)

## 새 종족 스킬 추가 방법
1. skill/ 에 Skill 구현 추가
2. skill/SkillRegistry.get() 에 종족 연결
3. Race.implemented() 갱신
