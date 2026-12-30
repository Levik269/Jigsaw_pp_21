# Ручная проверка порта Jigsaw Things 2 на NeoForge 1.21.1

Автоматические проверки: `./gradlew runGameTestServer` (12 тестов, `src/gametest`: `JigsawGameTests` — 8 тестов порта, `PortFixTests` — 4 теста исправлений по решениям владельца), `./gradlew runServer` (выделенный сервер до `Done`).
`./gradlew runClientTest` запускается с тестовым набором на classpath: плагин `gametest/client/PortCheckJeiPlugin` через 20 тиков после старта JEI пишет в `run/logs/latest.log` строки `[jeicheck]` — что JEI показывает в слоте результата рецептов paddle и arm (ожидается `x2`).
Готовая сцена для глаз: `./gradlew runClientTest` загружает мир `run/saves/porttest` — датапак `porttest` ставит мобов, стойки с бронёй, блоки и по таймеру включает оверлеи и «пургеновое» небо (см. `run/saves/porttest/datapacks/porttest`).

Везде ниже: креатив (`/gamemode creative`), читы включены. «Как в 1.20.1» — сравнивать со сборкой из `../jigsaw-1.20.1`.

## 1. Броня на игроке и стойках
| Команда | Ожидается |
|---|---|
| `/give @s jigsaw_pp:hazmat_helmet` (+ `_chestplate`, `_leggings`, `_boots`) и надеть | текстуры `hazmat_layer_1/2`, защита в тултипе: шлем 2, нагрудник 4, поножи 2, ботинки 1 |
| `/give @s jigsaw_pp:beaver_helmet`, `beaver_chestplate`, `beaver_boots` | своя модель бобра (`BeaverHatModel/BodyModel/BootsModel`), текстура `beaver_armor.png` |
| `/give @s jigsaw_pp:gas_mask_helmet`, `jotaro_hat`, `chick_mask`, `doctor_helmet`, `teeth`, `onion`, `merchant_mask`, `joker_nose`, `hitler_nose`, `clown_nose` | у каждой своя 3D-модель на голове (вид от 3-го лица, F5) |
| `/give @s jigsaw_pp:suicide_vest`, `junk`, `belly`, `bellyjunk`, `straps`, `alcoshirt`, `pudge_apron` | свои модели/текстуры на торсе |
| `/give @s jigsaw_pp:underwear`, `expectorator`, `military_boots` | текстуры на ногах |
| Надеть `chick_mask`, присесть (Shift) ~2 с | цыплёнок/звук как в 1.20.1 (счётчики `penis`/`chick` в компонентах) |
| `/enchant @s minecraft:protection 1` с бронёй мода в руке | применяется (теги `#minecraft:enchantable/*`) |
| `/summon minecraft:armor_stand ~ ~ ~2 {ArmorItems:[{},{},{id:"jigsaw_pp:belly",count:1},{id:"jigsaw_pp:gas_mask_helmet",count:1}]}` | модели брони рисуются и на стойке |

## 2. Модели всех сущностей
`/summon` каждого с `{NoAI:1b}`; модель, текстура и анимации ходьбы/атаки как в 1.20.1:
`jigsaw_pp:moss_elephant`, `blabbit`, `teapod_spider`, `black_teapod_spider`, `raw_teapod_spider`, `beaver_spider`, `stone_beaver`, `zombie_beaver`, `zombie_beaver_spawner`, `gentleman`, `gentleman_watching`, `cursed_cow`, `rocket`, `jetstream_chair`, `plunger` (бросить вантуз), `floppa_missile` (выстрел), `drist_tnt`, `pooclear_tnt`, `tntpot`, `nuclear_teapot` (поджечь блок), снаряды пилюль/гранат/слонопушки (выстрелить предметами из раздела 6).
- Паук-чайник/бобро-паук: высота глаз 0.65 (`/execute as @e[type=jigsaw_pp:teapod_spider] at @s anchored eyes run particle minecraft:flame ^ ^ ^`).
- Зомби-бобёр: детёныш (`{IsBaby:1b}`) меньше и быстрее; переход в утопленника нет (как было).

## 3. GUI пургеновой фабрики и фабрика целиком
1. `/setblock ~ ~ ~2 minecraft:furnace[lit=true]`, сверху `jigsaw_pp:factory_heater`, сверху `jigsaw_pp:purgen_factory` (или вместо печи `jigsaw_pp:creative_heat_source`).
2. ПКМ по фабрике с ведром воды — вода в баке (+1000 мБ, звук ведра), ведро возвращается.
3. ПКМ пустой рукой — GUI фабрики: бак рисуется (`FluidTankRenderer`), тултип с мБ.
4. Слоты: 0 — `minecraft:egg`, 1 — `jigsaw_pp:beaweed_block`, 2 — хлеб, 5 — `jigsaw_pp:empty_pilule`. Ожидается: пар/искры, свисток, прогресс-бар, через ~78 тиков (creative heat) в слоте 6 пилюля; вода −1000.
5. Воронка сверху кладёт в слоты 4/5 (катализатор/пилюли), сбоку — в 0–3 и 6, снизу забирает только 6. Труба/бак любого мода (fluid capability) видит бак с любой стороны.
6. Выйти/войти в мир — инвентарь, прогресс и бак сохранены.
7. JEI: категории «Purgen Factory», «Purgen Catalyst», «Elephanting»; фабрика — катализатор для первых двух.

## 4. Оверлеи
| Команда | Ожидается |
|---|---|
| `/effect give @s jigsaw_pp:poop 10` | оверлей `poop_overlay.png` на весь экран, полупрозрачный: мир виден сквозь глаза, рот и размытые края (до правки 22.12 фон был сплошным) |
| `/effect give @s jigsaw_pp:bvsod 10` | оверлей BVSOD |

## 5. Небо, туман, солнце, апокалипсис, поонами
| Команда | Ожидается |
|---|---|
| `/effect give @s jigsaw_pp:purgenman_blessing 100` | коричневое небо, коричневый туман/очистка, солнце `purgen_sun.png`, коричневый оттенок чанков (`LevelRendererMixin`, `FogRendererMixin`) |
| `/gamerule jigsaw_pp_purgen_enviroment true` | значение сохраняется (`/gamerule jigsaw_pp_purgen_enviroment`) |
| `/gamerule apoocalypse true`, подождать в оверворлде | эффекты апокалипсиса на мобов (`LivingEntityTickUpdate`), как в 1.20.1 |
| `/setblock ~ ~ ~3 jigsaw_pp:poonami` | волна поноса распространяется |
| `/gamerule poonamiSpeed 5` | волна быстрее (по умолчанию 20) |
| `/gamerule removePoonami true` | поонами исчезает |

## 6. Ракеты, гранаты, оружие, позы рук
- `/give @s jigsaw_pp:rocket`, поставить, ПКМ с `jigsaw_pp:poops`/бомбой/бирк — заряжается, садится, летит; при падении > 3 блоков ломается в предмет.
- `/give @s jigsaw_pp:jetstream_chair` — ставится, на нём сидят на той же высоте, что в 1.20.1.
- Гранаты: `purgen_smoke_grenade`, `ponos_smoke_grenade`, `gassy_smoke_grenade`, `smoke_smoke_grenade` — бросок, облако газа, пустая граната. `grenade_launcher` стреляет ими. Крафт `purgen_smoke_grenade` с advanced/crystal пилюлей даёт гранату с `jigsaw_pp:amplifier` 1/2.
- Оружие: `purgen_gun`/`purgen_machine_gun` (пилюли из инвентаря, осечка), `slon_gun`, `slon_gun_green`, `beaverzooka` (+`beaver_ammo`), `teapot_rifle`/`launcher`/`cannon`, `fart_gun`, `tree_launcher`, `extinguisher`, `plunger` (бросок, лояльность/тягун в дерьме).
- Позы рук (`PlayerRendererMixin`, `CustomArmPoseItem`): у пушек — поза прицеливания от 3-го лица.
- Отбрасывание у бобразуки/ракет чайника: как в 1.20.1 (`setKnockback`).
- `/enchant @s jigsaw_pp:purgen_armor_piercing` с `purgen_gun` в руке — работает; с луком — нет; стол зачарования даёт эти чары только на книги, книгу — на пушку через наковальню (решение владельца: только пушки и книги).

## 7. Жидкости
- `/give @s jigsaw_pp:ponos_bucket`, `jigsaw_pp:fat_bucket` — разлить; текстуры/туман внутри (`IClientFluidTypeExtensions`).
- Эффект `jigsaw_pp:poop_walking` — можно стоять на поносе (`LivingEntityCanStandOnFluidMixin`).
- Понос + лава/вода — взаимодействия `PonosFluidInteractionHandler`.
- Раздатчик с `shit_cup`, `fat_bucket`, `ponos_bucket`, бутылками газа — разливает/набирает.

## 8. Бюст Ленина с ножницами и раздатчиком
1. `/setblock ~ ~ ~2 jigsaw_pp:lenin_bust[honey_level=5]`.
2. ПКМ ножницами — выпадает 3× `jigsaw_pp:mold`, уровень сбрасывается, ножницы −1.
3. ПКМ пустой бутылкой — бутылка мёда.
4. Раздатчик с ножницами смотрит на бюст с `honey_level=5`, сигнал редстоуна — то же, что ножницы (`ShearsDispenserItemBehaviorMixin`).
5. Пчёлы залетают (до 3), бюст — POI `bee_home`.

## 9. JEI и книга
- С JEI (`-Pwith_jei=true`, по умолчанию): все три категории, клик по фабрике в JEI показывает её рецепты.
- Без JEI/Patchouli (`./gradlew runClient -Pwith_jei=false -Pwith_patchouli=false`): мод запускается, в логе нет ошибок `jigsaw_pp`.
- Patchouli: первый вход в мир — книга «Das Kapital» в инвентаре (`jigsaw-server.toml`, `giveBook`). Крафт: книга + `beaweed_nut`. Обе локализации (`/` смена языка на русский).

## 10. Исправления по решениям владельца
| Действие | Ожидается |
|---|---|
| Верстак: `minecraft:oak_boat` в любую клетку, забрать результат мышью, разложить по одному | 2 весла (`jigsaw_pp:paddle`) в двух ячейках |
| То же, shift-клик по результату | 1 весло в инвентаре, 2-е падает рядом и подбирается через ~2 с (так 1.21 обращается с остатком результата; в 1.20.1 оба ложились в одну ячейку стопкой 2) |
| Рецепт `arm` (железо, огненный стержень, громоотвод / алмаз, нагрудник бобра, ножницы / железо, огненный стержень, громоотвод) | то же, 2 руки |
| Автокрафтер с этими рецептами, перед ним сундук / пусто | в сундуке 2 ячейки по 1 / на земле 2 предмета |
| JEI: R на весле или руке | рецепт верстака, в слоте результата «2» |
| `/give @s jigsaw_pp:beaver_staff`, ПКМ рядом с каменным бобром, ни разу не ударив никого с Shift | без ошибок в логе, частицы и рёв, бобёр без цели |
| Ударить моба посохом с Shift, убить или удалить его (`/kill`), ПКМ рядом с бобром | без ошибок, бобёр без цели |
| Бюст Ленина, впустить 1–3 пчёл (`/summon minecraft:bee` рядом с цветами), выйти из мира и войти | пчёлы в бюсте остались и вылетают днём |
| Выделенный сервер (`runServer`) + клиент с JEI, категория «Purgen Factory» | purity/время в рецептах фабрики — нормальные числа (не миллиарды) |

## 11a. Плейтест 29.12
Автоматически: `./gradlew runGameTestServer` (`FactoryTests`).

| Действие | Ожидается |
|---|---|
| Пурген-пушка с кристальной пилюлей по мобам (лучше в сборке с Backpacked) | моб умирает от газа, игру не выкидывает |
| Фабрика: печь → нагреватель → фабрика, яйцо + бобровый блок + хлеб + пустые пилюли + вода; дождаться пилюли, не забирать | после первой пилюли фабрика затихает (нет свиста, стрелка полная); забрать пилюлю — через ≤ 0,5 с появляется следующая |
| Фабрика на огне (незерак + огонь под нагревателем) | варит, медленно (~78 с на партию) |
| Наведение на ракету в инвентаре (англ. язык) | «Sneak and use a baby villager named <x,z>…» и т. д. |
| Пустая тарелка: ПКМ хлебом, ПКМ сладким хлебом, ПКМ пустой рукой | хлебом — ничего; сладким — тарелка с хлебом, звук рамки, −1 хлеб; пустой рукой — хлеб в руке, звук подбора, тарелка пустая |

## 11. Плейтест 22.12
Автоматически: `./gradlew runGameTestServer` (`PlaytestReportTests`) и `touch run/jigsaw_probe.txt && ./gradlew runClientTest` (`gametest/client/PlaytestClientProbe`: жир, оверлей, снимки кадра игры в `run/screenshots/probe_*.png`, клиент закрывается сам; после — удалить `run/jigsaw_probe.txt`).

| Действие | Ожидается |
|---|---|
| Поставить слой 3×3 `jigsaw_pp:tntpot` на землю, поджечь середину | взрываются все 9 |
| Нырнуть в жир (`fat_bucket`) в выживании, постоять с головой | горишь/тушишься, туман жира, игра не падает |
| Бюст Ленина перед цветами, пчёлы рядом, ночь → день | ночью залетают, днём вылетают |
| Стрелять `poopis` | после взрыва изредка (20 %) лежит предмет `poopis` — так в оригинале |

## 12. Прочее
- Пилюли: `/give @s jigsaw_pp:basic_purgen_pilule[jigsaw_pp:purity=90,jigsaw_pp:duration_buff=200]` — тултип «90%», эффекты видны (≥50), съесть → Purgative 200+200 тиков, при purity ≥ 85 снимаются негативные эффекты.
- Мешочек пилюль: `jigsaw_pp:purgen_bundle` — ПКМ по пилюлям в слоте кладёт (макс. вес 32), тултип с сеткой (без «заблокированной» клетки), выпивание вынимает первую.
- Картины: `/give @s minecraft:painting[minecraft:entity_data={id:"minecraft:painting",variant:"jigsaw_pp:avebread"}]` — 3×4 блока; все 12 вариантов есть в случайных картинах.
- `/give @s jigsaw_pp:zombie_beaver_spawn_egg` и остальные яйца — спавнят своих мобов.
- Better Combat (`-Pwith_bettercombat=true`): оружие мода атакует анимациями из `weapon_attributes`.
- Create (`-Pwith_create=true`): рецепты `compat/create` видны в JEI (наполнение тотема поносом, прессование и т. д.).

## CI/CD и сборка по тегу

GitHub Actions запускает GameTests и обычный тестовый task Gradle при push в `port/1.21.1`, pull request и ручном запуске. При отправке нового тега дополнительно собирается JAR, но только после успешных тестов. Версия тега используется без изменений, включая префикс `v`, если он задан. Например:

```bash
git tag Beta-0.4
git push origin Beta-0.4
```

В Actions → соответствующий запуск → Artifacts будет `jigsawPP-Beta-0.4`, содержащий JAR и SHA-256. Версия внутри `META-INF/neoforge.mods.toml` также будет `Beta-0.4`. Проверка JAR не допускает расхождения и попадания GameTests в артефакт. При обычном push без тега публикации JAR нет. Локальная версия по умолчанию указана в `gradle.properties`; её можно переопределить:

```bash
./gradlew -Pmod_version=Beta-0.4 build
python3 tools/verify_release_jar.py Beta-0.4
```
