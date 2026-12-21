# Порт Jigsaw Things 2 (`jigsaw_pp`): Forge 1.20.1 → NeoForge 1.21.1

Источник: `master` @ `b260dd6`. Ветка порта: `port/1.21.1`. Эталон только для чтения: `../jigsaw-1.20.1` (git worktree).

## Как продолжать работу (после сжатия контекста / в новой сессии)

1. Прочитать этот файл целиком.
2. Таблицы чеклиста ниже генерируются: `python3 tools/porting_checklist.py . ../jigsaw-1.20.1`.
   Статусы правятся в `tools/porting_status.json` (ключи `java:<путь>`, `reg:<реестр>:<id>`, `mixin:<имя>`, `at:<строка>`, `res:<папка>`; ключ с `*` на конце задаёт статус всем элементам с таким префиксом), примечания — в `tools/porting_notes.json`.
3. ID реестров эталона и порта: `python3 tools/registry_ids.py <корень>`.
4. Исходники MC/NeoForge 1.21.1 для сверки сигнатур: `build/moddev/artifacts/neoforge-21.1.268-sources.jar`.

## Версии

| Что | Версия | Откуда проверено |
|---|---|---|
| Minecraft | 1.21.1 | |
| NeoForge | 21.1.268 | maven.neoforged.net, maven-metadata |
| ModDevGradle | 2.0.151 | maven.neoforged.net |
| Gradle | 8.14.3 | services.gradle.org |
| Parchment | 1.21.1 / 2024.11.17 | maven.parchmentmc.org |
| JEI | 19.76.1.484 (`jei-1.21.1-neoforge`, API common/neoforge) | maven.blamejared.com |
| Patchouli | 1.21.1-93-NEOFORGE (+ `:api`) | maven.blamejared.com |
| Create (runtime) | create-1.21.1 6.0.11-346; Ponder 1.0.92+mc1.21.1; Flywheel 1.0.7; Registrate MC1.21-1.3.0+67 (по POM Create) | maven.createmod.net |
| Better Combat (runtime) | 2.4.0+1.21.1-neoforge; cloth-config 15.0.166+neoforge; playeranimator 2.0.4+1.21.1-forge (обязательные зависимости BC по Modrinth API) | api.modrinth.com/maven |

Опциональные моды в локальных запусках переключаются свойствами `-Pwith_jei=… -Pwith_patchouli=… -Pwith_create=… -Pwith_bettercombat=…`.

## Подсчёт регистраций (эталон, `tools/registry_ids.py`)

Расхождения с предварительным подсчётом в задаче:
- **Items: 195**, а не 196: в `ModItems` ровно 195 незакомментированных `RegistryObject<Item>` (158 через `REGISTRY.register`, 37 через `block(...)`), других регистраций предметов в коде нет.
- Gamerules: 4 (`jigsaw_pp_purgen_enviroment`, `removePoonami`, `poonamiSpeed`, `apoocalypse`). Пустой класс `init/ModGamerules` ничего не регистрирует.
- Типы рецептов: 3 (`elephanting`, `purgen_catalyst`, `purgen_factory`) + 3 сериализатора.

## Решения по ходу порта

### Сборка
- `systemProp.minecraft.assets.skipDownload=true` — свойство ForgeGradle; ModDevGradle/NFRT его не читает и сам скачивает ассеты для `runClient`. Строка удалена, чтобы не вводить в заблуждение.
- Access transformer: строка `public-f Mob#mobInteract` ломает рекомпиляцию ванили в NFRT (подклассы переопределяют метод как `protected` → «weaker access»). Вызовов `mobInteract` извне иерархии `Mob` в коде мода нет, поэтому строка удалена.

### Регистрация
- `RegistryObject` → `DeferredHolder`; предметы/блоки — `DeferredRegister.Items/Blocks` + `DeferredItem/DeferredBlock`.
- Типы рецептов (`ElephantingRecipe.Type` и др.) в 1.20.1 не регистрировались — так и оставлено (регистрируются только 3 сериализатора).
- Картины (12) и чары `purgen_armor_piercing` — датапак-реестры с 1.21: `data/jigsaw_pp/painting_variant/*.json` (размеры пиксели/16), `data/jigsaw_pp/enchantment/purgen_armor_piercing.json`. В Java остались `ResourceKey`-константы с прежними именами полей (`ModPaintings.*`, `ModEnchantments.PURGEN_PIERCING`).
- Новый реестр-объект `armor_material` (23 записи, ID = прежние `ArmorMaterial#getName()`): с 1.20.5 материал брони — запись реестра. Это единственные новые ID относительно эталона, кроме data components.
- Новые data components (`jigsaw_pp:purity` и др., см. таблицу NBT) — замена NBT стаков.

### Предметы
- Анонимные `ArmorMaterial` → `ModArmorMaterials` (те же защита, зачаруемость, звук, ремонт, прочность брони, сопротивление отбрасыванию). Формулы `getDurabilityForType/getDefenseForType` оставлены в классах брони как статические методы. Прочность ставится в `Item.Properties`; прочность 0 (была у части слотов) в 1.20.1 значила «не ломается, стак 1» — `ModArmorMaterials.durability` повторяет это (в 1.21 `MAX_DAMAGE` обязан быть > 0).
- `getArmorTexture` возвращает `ResourceLocation` с тем же путём; у материала один слой — без слоя `HumanoidArmorLayer` 1.21 ничего не рисует.
- Анонимные `Tier`: `getLevel()` удалён → `getIncorrectBlocksForDrops()`: 0 → `incorrect_for_wooden_tool`, 1 → `incorrect_for_stone_tool`, 2 → `incorrect_for_iron_tool`, 3 → `incorrect_for_diamond_tool` (Forge 1.20.1 для несортированных тиров применял ровно эти ванильные правила уровней). Урон/скорость — `SwordItem/DiggerItem.createAttributes(tier, урон, скорость)` с прежними числами (формула урона та же: урон + бонус тира).
- `ItemStack#hurt(int, RandomSource, ServerPlayer)` удалён → `procedures/ut/LegacyItemHurt.hurt` — тело метода 1.20.1, включая бросок Unbreaking по формуле `DigDurabilityEnchantment` с переданным `RandomSource`.
- `FoodProperties.Builder`: `saturationMod` → `saturationModifier`, `alwaysEat` → `alwaysEdible`; `meat()` удалён в 1.20.5 → предметы, где он был, добавлены в `#minecraft:meat` (волки едят `#minecraft:wolf_food` ⊃ `#minecraft:meat`, как раньше `isMeat()`): все пилюли `AbstractPiluleItem`, purgen_bundle, beaweed_soup, dellist, fried_soup, gruel, marmoset, mold, pigkaxe, pomato, poo_pickaxe, pooped_bread, sawdust_soup, tallow, tube_19, useless_pie.
- `AbstractProjectileDispenseBehavior` удалён в 1.20.5 → `procedures/ut/LegacyProjectileDispenseBehavior` с тем же телом (сила 1.1, разброс 6.0, звук 1002). `BlockSource` стал record: `getLevel/getPos/getBlockState` → `level/pos/state`.
- `appendHoverText(…, Level, …)` → `(…, Item.TooltipContext, …)`; в телах параметр уровня нигде не использовался.

### Эффекты
- `MobEffect` → `Holder<MobEffect>` (`ModEffects.X` — `DeferredHolder`; NeoForge сделал `Holder.Reference#equals/hashCode` совместимыми с `DeferredHolder`, поэтому ключи карты эффектов совпадают). Сравнения `getEffect() == X` переписаны на `getEffect().is(X)`.
- `isDurationEffectTick` → `shouldApplyEffectTickThisTick`; `applyEffectTick` теперь возвращает `boolean` — везде `true` в конце (в 1.20.1 метод не мог снять эффект). `EggedEffect` по-прежнему снимает себя через `removeEffect` внутри тика; `LivingEntity#tickEffects` и в 1.20.1, и в 1.21.1 глотает `ConcurrentModificationException` — поведение то же.

### Модели
- `renderToBuffer(..., float r, g, b, a)` → `(..., int color)`; передача `red, green, blue, alpha` в части → `color`; литералы `1,1,1,1` → `-1`; прочие → `FastColor.ARGB32.colorFromFloat(a, r, g, b)` (FloppaMissile с альфой 0.0625).

### Сеть
- `SimpleChannel jigsaw_pp:messages` → payload'ы `jigsaw_pp:fluid_sync`, `jigsaw_pp:sync_rocket_data` (версия «1.0», `optional()`: старый канал принимал любую версию, в т.ч. отсутствие мода). `FluidStack` — `OPTIONAL_STREAM_CODEC` (пустой бак). NBT ракеты — `ByteBufCodecs.COMPOUND_TAG` (тот же лимит 2 МиБ, что `readNbt`). Клиентская часть вынесена в `networking/ClientPacketHandlers`.

<!-- решения дополняются по этапам -->

## Выбор событий урона (LivingHurt/LivingAttack/LivingDamage)

| Класс | 1.20.1 | 1.21.1 | Почему |
|---|---|---|---|
| `event/PigkaxeRecipe` | `LivingAttackEvent` | `LivingIncomingDamageEvent` | оба — самое начало `hurt`, до кадров неуязвимости и брони. Отличие: в 1.21 не срабатывает для неуязвимых/мёртвых/огнестойких-при-огне целей (свинья от игрока — не затронуто) |
| `event/EntityHurtWithBeaverKnife` | `LivingHurtEvent` | `LivingDamageEvent.Pre` | `LivingHurtEvent` стоял в начале `actuallyHurt` (после кадров неуязвимости, до брони); `Pre` — тоже в `actuallyHurt`, те же правила кадров, но после брони. Обработчик сумму урона не читает. `LivingIncomingDamageEvent` срабатывал бы и при ударах в кадрах неуязвимости |
| `event/DamagedWithVestEvent` | `LivingDamageEvent` | `LivingDamageEvent.Pre` | то же место (после брони/поглощения, до изменения здоровья); сумма не используется |

## Тики (TickEvent → Pre/Post)

| Класс | 1.20.1 | 1.21.1 | Частота |
|---|---|---|---|
| `JigsawPpMod#tick` (`queueServerWork`) | `TickEvent.ServerTickEvent`, `phase == END` | `ServerTickEvent.Post` | 1 раз за тик, как было |
| анонимные таймеры MCreator (`BeaverzookaEntity`, `EntityHurtWithBeaverKnife`, `FatFluidBlock`, `EggsItem`, …) | `ServerTickEvent`, `phase == END` | `ServerTickEvent.Post` | 1 раз за тик |
| `event/apoocalypse/LivingEntityTickUpdate` | `LivingEvent.LivingTickEvent` (начало `LivingEntity#tick`, фазы нет) | `EntityTickEvent.Pre` + `instanceof LivingEntity` | 1 раз за тик сущности (`LivingTickEvent` не имел фаз, двойного срабатывания не было) |

Других обработчиков `TickEvent` без проверки фазы в коде нет.

## NBT стаков → Data Components

| Ключ | Тип | Кто пишет | Кто читает | Дефолт | Компонент |
|---|---|---|---|---|---|
| `purity` | int | `AbstractPiluleItem.setPurity`, `PurgenPiluleBuilder`, JEI `PurgenFactoryCategory` | `AbstractPiluleItem` (тултип, `purity`, `comparePilules`), `PurgenPiluleBuilder` | 0 | `jigsaw_pp:purity` |
| `duration_buff` | int | `setDurationBuff`, `PurgenPiluleBuilder`, JEI | `AbstractPiluleItem` (тултип, `finishUsingItem`, `comparePilules`), `PurgenPiluleBuilder` | 0 | `jigsaw_pp:duration_buff` |
| `CustomPotionEffects` (`PotionUtils`) | список эффектов | `PurgenPiluleBuilder`, `ParsePotion`, `MossElephantThumbItem`, JEI | пилюли, рецепты, фабрика | пусто | `minecraft:potion_contents` через `LegacyPotionUtils` (дописывание, копии) |
| `amplifier` | int | `PurgenGrenadeItem.setPurity`, рецепты гранат (`nbt` → `components`) | `PurgenGrenadeItem` | 0 | `jigsaw_pp:amplifier` |
| `to_display` / `int` / `float` / `float_alt` | String / int / float / float | `AbstractPurgenRecipeHelperItem` (JEI) | его тултип | "" / 0 / 0 / 0 | `jigsaw_pp:to_display`, `:int`, `:float`, `:float_alt` |
| `penis` / `sus` / `chick` | double / bool / double | `ChickMaskItem`, `procedures/Honk` | они же | 0 / false / 0 | `jigsaw_pp:penis`, `:sus`, `:chick` |
| `cc2` | double | `OnionItem` | он же | 0 | `jigsaw_pp:cc2` |
| `DigSpeed` | double | `ElephantPickaxeItem` | он же | 0 | `jigsaw_pp:dig_speed` (путь ID должен быть в нижнем регистре) |
| `chance` | bool | `BeaverKnifeItem` | `EntityHurtWithBeaverKnife` | false | `jigsaw_pp:chance` |
| `victim` | UUID | `BeaverStaffItem.setVictim` | `BeaverStaffItem.victim` | нет (NPE, см. баги) | `jigsaw_pp:victim` |
| `jigsaw_pp:pilules` | список стаков | `PurgenBundleItem` | он же | ключа нет | `jigsaw_pp:pilules` (значение `BundleContents`) |
| `patchouli:book` | строка | `PatchouliGiving` | Patchouli | — | компонент Patchouli через `PatchouliAPI.getBookStack` |
| `EntityTag` (спавн из предмета) | — | — | `RocketItem`, `JetstreamChairItem` | — | `EntityType.createDefaultStackConfig` (компонент `entity_data`) |

Не NBT стака (остались `getPersistentData` сущностей, без изменений): `fused`, `fall_rocket`, `rocket_counter1` (`RocketEntity`), `counter1`, `counter2` (`JetstreamChairEntity`), `health_d`, `health_i` и т. п.

Проверка складывания: значения компонентов участвуют в `equals`, поэтому стаки с разными значениями не складываются, с одинаковыми — складываются; `BundleContents` сравнивает стаки по содержимому.

## Баги оригинала

<!-- не чинить молча; исключение — то, что роняет игру на 1.21.1 -->
- **Чтение NBT создавало пустой тег.** `getOrCreateTag()` в «читающих» местах (`AbstractPiluleItem#purity`, тултип, `comparePilules`, `PurgenPiluleBuilder` и др.) вешал на стак пустой `{}`; стак с `{}` не складывался со стаком без тега. У компонентов чтение побочных эффектов не имеет, воспроизвести «пустой тег» нечем — это единственное отличие в складывании (стаки с разными значениями по-прежнему не складываются, с одинаковыми — складываются).
- **`BeaverStaffItem#victim`** при неустановленной жертве: `CompoundTag#getUUID` бросал `NullPointerException` (задача сервера падала с ошибкой в логе). Сохранено через `Objects.requireNonNull`.
- **`EntityHurtWithBeaverKnife`** пишет компонент в `ItemStack.EMPTY`, если атакующий не `LivingEntity` (в 1.20.1 так же создавался тег у общего `EMPTY`). Не исправлено.
- **`purgen_armor_piercing` на столе зачарования.** В 1.20.1 категория была `BOW`, а `canEnchant` — только `PurgenGunItem`: стол предлагал чары для **луков** (где они ничего не делают), наковальня — только для пушек. В 1.21 «предлагается на столе» = `primary_items ⊂ supported_items`, такое расхождение данными не выражается. Перенесено: `supported_items` = пушки, на столе — книги (как и раньше); луки больше не получают бесполезные чары. Если нужно вернуть луки — добавить их в `supported_items` (тогда их можно будет и на наковальне).

## Непереносимое / отложенное

- **`paddle` и `arm`: рецепт давал 2 штуки нештабелируемого предмета** (`stacksTo(1)`). Forge 1.20.1 не проверял `count` и выдавал «перестак» из 2 предметов; кодек результата 1.21 (`ItemStack.STRICT_CODEC`) такие рецепты не загружает — рецепт пропал бы целиком. Поставлено `count: 1`. **Нужно решение владельца**: оставить 1 или выдавать 2 отдельных предмета (это потребует своего типа рецепта).
- **`patchouli:shapeless_book_recipe`** в Patchouli 1.21.1 удалён. Рецепт книги — ванильный `crafting_shapeless` с результатом `patchouli:guide_book` и компонентом `patchouli:book = jigsaw_pp:kapital` (те же ингредиенты), под условием `neoforge:mod_loaded patchouli` (без Patchouli рецепт и раньше не загружался, только с ошибкой в логе).
- **Конфиг Forge `zombieBabyChance`/`zombieBaseSummonChance`** в NeoForge 21.1 отсутствует: `BeaverZombieEntity` использует значения по умолчанию Forge (0.05 и 0.1).
- **`ForgeEventFactory.onBucketUse` (FillBucketEvent)** в NeoForge 21.1 удалён: `ShitCupItem`, `AbstractGasBottleItem` ведут себя так, будто ни один слушатель не вмешался (как без других модов в 1.20.1).
- **Цвет частицы `ENTITY_EFFECT` у газов.** В 1.20.1 цвет брался из скорости частицы (у эмиттеров ≈ гаусс×0.01, т. е. почти чёрный); в 1.21 цвет — часть опции. Задан чёрный `ColorParticleOption`.
- **Отступы пассажиров.** `getPassengersRidingOffset`/`getMyRidingOffset` (1.20.1) заменены точками крепления (1.20.2). Для транспорта мода (ракета, кресло, пауки) позиция пересчитана так, чтобы совпадать с 1.20.1 для игрока, скелета, зомби, чешуйницы, эндермита и бобра-зомби; для прочих пассажиров 1.21 использует свои точки крепления, точного совпадения с 1.20.1 нет.
- **`MeleeAttackGoal`**: в 1.21 атака проверяется пересечением хитбоксов и прямой видимостью. Для мобов мода сохранена проверка 1.20.1 (квадрат дистанции и `getAttackReachSqr`, без проверки видимости) — `procedures/ut/LegacyMeleeAttackGoal`. Порог пересчёта пути в `tick()` теперь считается по обычной, а не «воспринимаемой» дистанции (поля приватные).

## Чеклист

### Сводка
<!-- BEGIN:summary -->
| Статус | Пунктов |
|---|---|
| не начато | 891 |
<!-- END:summary -->

### Реестры
<!-- BEGIN:registry -->
| Реестр | ID | Статус | Примечание |
|---|---|---|---|
| block | `beaver_computer` | не начато |  |
| block | `beaweed` | не начато |  |
| block | `beaweed_block` | не начато |  |
| block | `blabegg` | не начато |  |
| block | `black_teapot` | не начато |  |
| block | `bottle_o_pricel` | не начато |  |
| block | `chocolate_block` | не начато |  |
| block | `coal_fossil` | не начато |  |
| block | `coprolite` | не начато |  |
| block | `creative_heat_source` | не начато |  |
| block | `diamond_iron_block` | не начато |  |
| block | `drist_tnt` | не начато |  |
| block | `factory_heater` | не начато |  |
| block | `farfuhrer` | не начато |  |
| block | `fat_block` | не начато |  |
| block | `fat_fluid_block` | не начато |  |
| block | `kega` | не начато |  |
| block | `kega_null` | не начато |  |
| block | `lenin_bust` | не начато |  |
| block | `mold_block` | не начато |  |
| block | `nuclear_teapot` | не начато |  |
| block | `pig_tuffyak` | не начато |  |
| block | `plate_bread` | не начато |  |
| block | `plate_empty` | не начато |  |
| block | `ponos_fluid_block` | не начато |  |
| block | `pooclear_tnt` | не начато |  |
| block | `poonami` | не начато |  |
| block | `pooped_bricks` | не начато |  |
| block | `pork_block` | не начато |  |
| block | `psycho_stone` | не начато |  |
| block | `purgen_factory` | не начато |  |
| block | `pw_hat` | не начато |  |
| block | `randompot` | не начато |  |
| block | `raw_teapot` | не начато |  |
| block | `shit_block` | не начато |  |
| block | `teapot` | не начато |  |
| block | `thron` | не начато |  |
| block | `tntpot` | не начато |  |
| block | `yoba` | не начато |  |
| block | `yoba_poop` | не начато |  |
| block_entity_type | `lenin_bust_be` | не начато |  |
| block_entity_type | `purgen_factory_be` | не начато |  |
| creative_mode_tab | `jigsaw_tab` | не начато |  |
| enchantment | `purgen_armor_piercing` | не начато |  |
| entity_type | `abstract_emitter` | не начато |  |
| entity_type | `beaver_bomb` | не начато |  |
| entity_type | `beaver_spider` | не начато |  |
| entity_type | `beaverzooka_entity` | не начато |  |
| entity_type | `blabbit` | не начато |  |
| entity_type | `black_teapod_spider` | не начато |  |
| entity_type | `brownhole_gas_emitter` | не начато |  |
| entity_type | `cursed_cow` | не начато |  |
| entity_type | `drist_tnt` | не начато |  |
| entity_type | `drist_tnt_stick` | не начато |  |
| entity_type | `emitter_projectile` | не начато |  |
| entity_type | `exitnguisher_projectile` | не начато |  |
| entity_type | `fart_gas_emitter` | не начато |  |
| entity_type | `floppa_missile` | не начато |  |
| entity_type | `gas_emitter` | не начато |  |
| entity_type | `gassy_grenade_projectile` | не начато |  |
| entity_type | `gentleman` | не начато |  |
| entity_type | `gentleman_watching` | не начато |  |
| entity_type | `jetstream_chair` | не начато |  |
| entity_type | `moss_elephant` | не начато |  |
| entity_type | `nuclear_teapot` | не начато |  |
| entity_type | `nuclear_teapot_missile_entity` | не начато |  |
| entity_type | `plunger` | не начато |  |
| entity_type | `ponos_grenade_projectile` | не начато |  |
| entity_type | `pooclear_tnt` | не начато |  |
| entity_type | `poop_gas_emitter` | не начато |  |
| entity_type | `poopis` | не начато |  |
| entity_type | `poops` | не начато |  |
| entity_type | `purgative_gas_emitter` | не начато |  |
| entity_type | `purgen_grenade_projectile` | не начато |  |
| entity_type | `purgen_pilule_projectile` | не начато |  |
| entity_type | `raw_teapod_spider` | не начато |  |
| entity_type | `rocket` | не начато |  |
| entity_type | `slon_gun_green_projectile` | не начато |  |
| entity_type | `slon_gun_projectile` | не начато |  |
| entity_type | `smoke_gas_emitter` | не начато |  |
| entity_type | `smoke_grenade_projectile` | не начато |  |
| entity_type | `stone_beaver` | не начато |  |
| entity_type | `sweet_bread` | не начато |  |
| entity_type | `teapod_spider` | не начато |  |
| entity_type | `teapot_missile_entity` | не начато |  |
| entity_type | `tntpot` | не начато |  |
| entity_type | `tree_projectile` | не начато |  |
| entity_type | `zombie_beaver` | не начато |  |
| entity_type | `zombie_beaver_spawner` | не начато |  |
| fluid | `fat` | не начато |  |
| fluid | `flowing_fat` | не начато |  |
| fluid | `flowing_ponos` | не начато |  |
| fluid | `ponos` | не начато |  |
| fluid_type | `fat` | не начато |  |
| fluid_type | `ponos` | не начато |  |
| gamerule | `apoocalypse` | не начато |  |
| gamerule | `jigsaw_pp_purgen_enviroment` | не начато |  |
| gamerule | `poonamiSpeed` | не начато |  |
| gamerule | `removePoonami` | не начато |  |
| item | `admin_stick` | не начато |  |
| item | `advanced_purgen_pilule` | не начато |  |
| item | `alcoshirt` | не начато |  |
| item | `arm` | не начато |  |
| item | `basic_purgen_pilule` | не начато |  |
| item | `batch_size_card` | не начато |  |
| item | `beaver_ammo` | не начато |  |
| item | `beaver_axe` | не начато |  |
| item | `beaver_bomb` | не начато |  |
| item | `beaver_boots` | не начато |  |
| item | `beaver_chestplate` | не начато |  |
| item | `beaver_computer` | не начато |  |
| item | `beaver_helmet` | не начато |  |
| item | `beaver_knife` | не начато |  |
| item | `beaver_spider_spawn_egg` | не начато |  |
| item | `beaver_staff` | не начато |  |
| item | `beaver_staff_honey` | не начато |  |
| item | `beaverzooka` | не начато |  |
| item | `beaweed_block` | не начато |  |
| item | `beaweed_checker` | не начато |  |
| item | `beaweed_dust` | не начато |  |
| item | `beaweed_nut` | не начато |  |
| item | `beaweed_plate` | не начато |  |
| item | `beaweed_scum` | не начато |  |
| item | `beaweed_seeds` | не начато |  |
| item | `beaweed_soup` | не начато |  |
| item | `belly` | не начато |  |
| item | `bellyjunk` | не начато |  |
| item | `big_nuclear_teapot` | не начато |  |
| item | `big_teapot` | не начато |  |
| item | `blabball` | не начато |  |
| item | `blabbit_spawn_egg` | не начато |  |
| item | `blabegg` | не начато |  |
| item | `black_teapod_spider_spawn_egg` | не начато |  |
| item | `black_teapot` | не начато |  |
| item | `bottle_o_pricel` | не начато |  |
| item | `brown_cutlass` | не начато |  |
| item | `carrot_coil` | не начато |  |
| item | `chick_mask` | не начато |  |
| item | `chocolate_block` | не начато |  |
| item | `clown_nose` | не начато |  |
| item | `coal_fossil` | не начато |  |
| item | `coprolite` | не начато |  |
| item | `creative_heat_source` | не начато |  |
| item | `cross` | не начато |  |
| item | `crystal_purgen_pilule` | не начато |  |
| item | `cursed_cow_spawn_egg` | не начато |  |
| item | `dellist` | не начато |  |
| item | `detonator` | не начато |  |
| item | `diamond_iron_block` | не начато |  |
| item | `diamond_iron_ingot` | не начато |  |
| item | `doctor_helmet` | не начато |  |
| item | `drist_button` | не начато |  |
| item | `drist_tnt` | не начато |  |
| item | `drist_tnt_stick` | не начато |  |
| item | `eggs` | не начато |  |
| item | `elephant_pickaxe` | не начато |  |
| item | `empty_bottle` | не начато |  |
| item | `empty_pilule` | не начато |  |
| item | `empty_rocket` | не начато |  |
| item | `ershik` | не начато |  |
| item | `expectorator` | не начато |  |
| item | `extinguisher` | не начато |  |
| item | `factory_heater` | не начато |  |
| item | `farfuhrer` | не начато |  |
| item | `fart_bottle` | не начато |  |
| item | `fart_gun` | не начато |  |
| item | `fat_block` | не начато |  |
| item | `fat_bucket` | не начато |  |
| item | `fitting` | не начато |  |
| item | `fork` | не начато |  |
| item | `fried_beaweed_seeds` | не начато |  |
| item | `fried_soup` | не начато |  |
| item | `friendship_fan` | не начато |  |
| item | `gas_mask_helmet` | не начато |  |
| item | `gassy_smoke_grenade` | не начато |  |
| item | `gassy_smoke_grenade_empty` | не начато |  |
| item | `gay` | не начато |  |
| item | `grenade_launcher` | не начато |  |
| item | `gruel` | не начато |  |
| item | `half_heart_of_the_sea` | не начато |  |
| item | `hazmat_boots` | не начато |  |
| item | `hazmat_chestplate` | не начато |  |
| item | `hazmat_helmet` | не начато |  |
| item | `hazmat_leggings` | не начато |  |
| item | `hitler_nose` | не начато |  |
| item | `hot_fat` | не начато |  |
| item | `jetstream_chair` | не начато |  |
| item | `joker_nose` | не начато |  |
| item | `jotaro_hat` | не начато |  |
| item | `junk` | не начато |  |
| item | `kega` | не начато |  |
| item | `kega_null` | не начато |  |
| item | `ladle` | не начато |  |
| item | `lenin_bust` | не начато |  |
| item | `marmoset` | не начато |  |
| item | `merchant_mask` | не начато |  |
| item | `military_boots` | не начато |  |
| item | `mold` | не начато |  |
| item | `mold_block` | не начато |  |
| item | `moss_elephant_pickaxe` | не начато |  |
| item | `moss_elephant_spawn_egg` | не начато |  |
| item | `moss_elephant_thumb` | не начато |  |
| item | `nuclear_purgen_pilule` | не начато |  |
| item | `nuclear_teapot` | не начато |  |
| item | `nutcracker` | не начато |  |
| item | `onion` | не начато |  |
| item | `paddle` | не начато |  |
| item | `pig_tuffyak` | не начато |  |
| item | `pigkaxe` | не начато |  |
| item | `pirate_cutlass` | не начато |  |
| item | `pizdoor` | не начато |  |
| item | `plate_bread` | не начато |  |
| item | `plate_empty` | не начато |  |
| item | `plunger` | не начато |  |
| item | `pomato` | не начато |  |
| item | `ponos_bucket` | не начато |  |
| item | `ponos_cutlass` | не начато |  |
| item | `ponos_smoke_grenade` | не начато |  |
| item | `ponos_smoke_grenade_empty` | не начато |  |
| item | `poo_pickaxe` | не начато |  |
| item | `pooclear_tnt` | не начато |  |
| item | `poonami` | не начато |  |
| item | `poop_bottle` | не начато |  |
| item | `pooped_bread` | не начато |  |
| item | `pooped_bricks` | не начато |  |
| item | `poopis` | не начато |  |
| item | `poops` | не начато |  |
| item | `pork_block` | не начато |  |
| item | `prh_clock` | не начато |  |
| item | `prh_purity` | не начато |  |
| item | `prh_tnt` | не начато |  |
| item | `pricel_rapier` | не начато |  |
| item | `psycho_stone` | не начато |  |
| item | `pudge_apron` | не начато |  |
| item | `purgen_bundle` | не начато |  |
| item | `purgen_factory` | не начато |  |
| item | `purgen_factory_big_thumb` | не начато |  |
| item | `purgen_gun` | не начато |  |
| item | `purgen_machine_gun` | не начато |  |
| item | `purgen_smoke_grenade` | не начато |  |
| item | `purgen_smoke_grenade_empty` | не начато |  |
| item | `pw_hat` | не начато |  |
| item | `radiation_catalyst_activated` | не начато |  |
| item | `radiation_catalyst_non_activated` | не начато |  |
| item | `radio_hat` | не начато |  |
| item | `randompot` | не начато |  |
| item | `raw_teapod_spider_spawn_egg` | не начато |  |
| item | `raw_teapot` | не начато |  |
| item | `road_sign` | не начато |  |
| item | `rocket` | не начато |  |
| item | `rose_bottle` | не начато |  |
| item | `sapper_shovel` | не начато |  |
| item | `sawdust_soup` | не начато |  |
| item | `shishkin` | не начато |  |
| item | `shit_block` | не начато |  |
| item | `shit_cup` | не начато |  |
| item | `shit_stick` | не начато |  |
| item | `skewer` | не начато |  |
| item | `slave_boots` | не начато |  |
| item | `slave_chestplate` | не начато |  |
| item | `slave_helmet` | не начато |  |
| item | `slave_leggings` | не начато |  |
| item | `slon_gun` | не начато |  |
| item | `slon_gun_green` | не начато |  |
| item | `slongun_costil` | не начато |  |
| item | `smart_beaweed_plate` | не начато |  |
| item | `smoke_smoke_grenade` | не начато |  |
| item | `smoke_smoke_grenade_empty` | не начато |  |
| item | `stone_beaver_spawn_egg` | не начато |  |
| item | `straps` | не начато |  |
| item | `strawberry_elephant_pickaxe` | не начато |  |
| item | `suicide_vest` | не начато |  |
| item | `sweet_bread` | не начато |  |
| item | `tallow` | не начато |  |
| item | `teapod_spider_spawn_egg` | не начато |  |
| item | `teapot` | не начато |  |
| item | `teapot_cannon` | не начато |  |
| item | `teapot_drill` | не начато |  |
| item | `teapot_hammer` | не начато |  |
| item | `teapot_launcher` | не начато |  |
| item | `teapot_rifle` | не начато |  |
| item | `teeth` | не начато |  |
| item | `thron` | не начато |  |
| item | `tntpot` | не начато |  |
| item | `totem_of_shit` | не начато |  |
| item | `tree_launcher` | не начато |  |
| item | `tube_19` | не начато |  |
| item | `underwear` | не начато |  |
| item | `unfueled_rocket` | не начато |  |
| item | `useless_pie` | не начато |  |
| item | `yoba` | не начато |  |
| item | `yoba_poop` | не начато |  |
| item | `zombie_beaver_spawn_egg` | не начато |  |
| item | `zombie_beaver_spawner_spawn_egg` | не начато |  |
| mob_effect | `bvsod` | не начато |  |
| mob_effect | `egged` | не начато |  |
| mob_effect | `empregnation` | не начато |  |
| mob_effect | `meteorism` | не начато |  |
| mob_effect | `poop` | не начато |  |
| mob_effect | `poop_walking` | не начато |  |
| mob_effect | `purgative` | не начато |  |
| mob_effect | `purgenman_blessing` | не начато |  |
| mob_effect | `radiation` | не начато |  |
| mob_effect | `random_bad_effect` | не начато |  |
| mob_effect | `random_good_effect` | не начато |  |
| mob_effect | `rectal_thrust` | не начато |  |
| mob_effect | `unlevitation` | не начато |  |
| painting_variant | `avebread` | не начато |  |
| painting_variant | `balls` | не начато |  |
| painting_variant | `beavernazi` | не начато |  |
| painting_variant | `blabbit` | не начато |  |
| painting_variant | `ded` | не начато |  |
| painting_variant | `dedsad` | не начато |  |
| painting_variant | `dristpunk2` | не начато |  |
| painting_variant | `pag` | не начато |  |
| painting_variant | `potsight` | не начато |  |
| painting_variant | `pug` | не начато |  |
| painting_variant | `slonik` | не начато |  |
| painting_variant | `svyatostrun` | не начато |  |
| particle_type | `fart_cloud` | не начато |  |
| particle_type | `fly` | не начато |  |
| particle_type | `kega_boom` | не начато |  |
| particle_type | `pig_cloud` | не начато |  |
| particle_type | `poop` | не начато |  |
| particle_type | `poop_bubble` | не начато |  |
| particle_type | `poop_cloud` | не начато |  |
| particle_type | `purgative_cloud` | не начато |  |
| point_of_interest_type | `lenin_bust` | не начато |  |
| potion | `bvsod_potion` | не начато |  |
| potion | `egged_potion` | не начато |  |
| potion | `empregnation_potion` | не начато |  |
| potion | `meteorism_potion` | не начато |  |
| potion | `poop_potion` | не начато |  |
| potion | `poop_walking_potion` | не начато |  |
| potion | `purgative_potion` | не начато |  |
| potion | `purgenman_blessing_potion` | не начато |  |
| potion | `rectal_thrust_potion` | не начато |  |
| potion | `unlevitation_potion` | не начато |  |
| recipe_serializer | `elephanting` | не начато |  |
| recipe_serializer | `purgen_catalyst` | не начато |  |
| recipe_serializer | `purgen_factory` | не начато |  |
| recipe_type_id | `elephanting` | не начато |  |
| recipe_type_id | `purgen_catalyst` | не начато |  |
| recipe_type_id | `purgen_factory` | не начато |  |
| sound_event | `alpha_bomb` | не начато |  |
| sound_event | `beaver_spider_ambient` | не начато |  |
| sound_event | `beaver_spider_chop` | не начато |  |
| sound_event | `beaverzombie_ambient_1` | не начато |  |
| sound_event | `beaverzombie_ambient_2` | не начато |  |
| sound_event | `beaverzombie_ambient_3` | не начато |  |
| sound_event | `beaverzombie_ambient_4` | не начато |  |
| sound_event | `beaverzombie_ambient_5` | не начато |  |
| sound_event | `blabbit_live_0` | не начато |  |
| sound_event | `blabbit_live_1` | не начато |  |
| sound_event | `blabbit_live_2` | не начато |  |
| sound_event | `blabbit_live_3` | не начато |  |
| sound_event | `clown_horn` | не начато |  |
| sound_event | `factory_heater` | не начато |  |
| sound_event | `fart` | не начато |  |
| sound_event | `moss_elephant_angry_proot` | не начато |  |
| sound_event | `moss_elephant_proot` | не начато |  |
| sound_event | `whistle` | не начато |  |
<!-- END:registry -->

### Mixins
<!-- BEGIN:mixins -->
| Mixin | Сторона | Статус | Примечание |
|---|---|---|---|
| `ShearsDispenserItemBehaviorMixin` | mixins | не начато |  |
| `LivingEntityCanStandOnFluidMixin` | mixins | не начато |  |
| `client.PlayerRendererMixin` | client | не начато |  |
| `client.LevelRendererMixin` | client | не начато |  |
| `client.FogRendererMixin` | client | не начато |  |
<!-- END:mixins -->

### Access transformer
<!-- BEGIN:at -->
| Строка 1.20.1 | Статус | Что стало |
|---|---|---|
| `public net.minecraft.server.MinecraftServer f_129744_` | не начато |  |
| `public net.minecraft.world.item.crafting.RecipeManager$byType` | не начато |  |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity$BeeData` | не начато |  |
| `public-f net.minecraft.world.entity.Mob m_6096_(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;` | не начато |  |
| `public net.minecraft.world.entity.Mob m_21499_(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;` | не начато |  |
| `public net.minecraft.world.level.block.BeehiveBlock m_49603_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V` | не начато |  |
| `public net.minecraft.world.level.block.BeehiveBlock m_49654_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z` | не начато |  |
| `public net.minecraft.world.level.block.BeehiveBlock m_49649_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V` | не начато |  |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity m_155161_(Lnet/minecraft/nbt/CompoundTag;)V` | не начато |  |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity m_58736_(ILnet/minecraft/world/entity/animal/Bee;)V` | не начато |  |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity m_58759_(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BeehiveBlockEntity$BeeReleaseStatus;)Ljava/util/List;` | не начато |  |
| `public net.minecraft.world.entity.LivingEntity m_262803_()Lnet/minecraft/world/phys/Vec3;` | не начато |  |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity f_58732_` | не начато |  |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity f_58733_` | не начато |  |
| `public-f net.minecraft.client.renderer.LevelRenderer f_109458_` | не начато |  |
<!-- END:at -->

### Ресурсы
<!-- BEGIN:resources -->
| Папка 1.20.1 | Файлов | Статус | Примечание |
|---|---|---|---|
| `.` | 2 | не начато |  |
| `META-INF` | 2 | не начато |  |
| `assets/jigsaw_pp` | 1 | не начато |  |
| `assets/jigsaw_pp/blockstates` | 38 | не начато |  |
| `assets/jigsaw_pp/lang` | 2 | не начато |  |
| `assets/jigsaw_pp/models/block` | 55 | не начато |  |
| `assets/jigsaw_pp/models/item` | 211 | не начато |  |
| `assets/jigsaw_pp/particles` | 8 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/categories` | 8 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/entries/fauna` | 6 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/entries/flora` | 1 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/entries/poop_basics` | 1 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/entries/purgen` | 7 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/categories` | 8 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/entries/fauna` | 6 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/entries/flora` | 1 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/entries/poop_basics` | 1 | не начато |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/entries/purgen` | 7 | не начато |  |
| `assets/jigsaw_pp/sounds` | 20 | не начато |  |
| `assets/jigsaw_pp/textures/block` | 85 | не начато |  |
| `assets/jigsaw_pp/textures/block/shit` | 1 | не начато |  |
| `assets/jigsaw_pp/textures/entity` | 19 | не начато |  |
| `assets/jigsaw_pp/textures/environment` | 1 | не начато |  |
| `assets/jigsaw_pp/textures/gui` | 7 | не начато |  |
| `assets/jigsaw_pp/textures/item` | 157 | не начато |  |
| `assets/jigsaw_pp/textures/mob_effect` | 13 | не начато |  |
| `assets/jigsaw_pp/textures/models/armor` | 25 | не начато |  |
| `assets/jigsaw_pp/textures/painting` | 12 | не начато |  |
| `assets/jigsaw_pp/textures/particle` | 17 | не начато |  |
| `data/forge/tags/items` | 5 | не начато |  |
| `data/forge/tags/items/crops` | 1 | не начато |  |
| `data/forge/tags/items/vegetables` | 1 | не начато |  |
| `data/jigsaw_pp/attack_animations` | 3 | не начато |  |
| `data/jigsaw_pp/forge/biome_modifier` | 6 | не начато |  |
| `data/jigsaw_pp/loot_tables/blocks` | 5 | не начато |  |
| `data/jigsaw_pp/loot_tables/entities` | 3 | не начато |  |
| `data/jigsaw_pp/patchouli_books/kapital` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/blasting` | 4 | не начато |  |
| `data/jigsaw_pp/recipes/compat` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/compacting` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/crushing` | 3 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/cutting` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/deploying` | 3 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/draining` | 2 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/filling` | 3 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/item_application` | 2 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/milling` | 2 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/mixing` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/compat/create/pressing` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/compat/everythingisedibleeie` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/compat/railways_liquid_fuel` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/compat/tconstruct` | 4 | не начато |  |
| `data/jigsaw_pp/recipes/compat/thermal` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/crafting` | 97 | не начато |  |
| `data/jigsaw_pp/recipes/crafting/beaweed` | 8 | не начато |  |
| `data/jigsaw_pp/recipes/crafting/grenades` | 6 | не начато |  |
| `data/jigsaw_pp/recipes/crafting/legacy_armor` | 12 | не начато |  |
| `data/jigsaw_pp/recipes/crafting/materials` | 7 | не начато |  |
| `data/jigsaw_pp/recipes/crafting/purgen_ammunition` | 6 | не начато |  |
| `data/jigsaw_pp/recipes/elephanting` | 5 | не начато |  |
| `data/jigsaw_pp/recipes/purgen_catalyst` | 13 | не начато |  |
| `data/jigsaw_pp/recipes/purgen_factory/lava` | 5 | не начато |  |
| `data/jigsaw_pp/recipes/purgen_factory/milk` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/purgen_factory/poop` | 2 | не начато |  |
| `data/jigsaw_pp/recipes/purgen_factory/water` | 4 | не начато |  |
| `data/jigsaw_pp/recipes/smelting` | 1 | не начато |  |
| `data/jigsaw_pp/recipes/smoking` | 3 | не начато |  |
| `data/jigsaw_pp/recipes/stonecutting` | 1 | не начато |  |
| `data/jigsaw_pp/tags/items` | 8 | не начато |  |
| `data/jigsaw_pp/weapon_attributes` | 30 | не начато |  |
| `data/jigsaw_pp/worldgen/configured_feature` | 1 | не начато |  |
| `data/jigsaw_pp/worldgen/placed_feature` | 1 | не начато |  |
| `data/minecraft/tags/blocks` | 4 | не начато |  |
| `data/minecraft/tags/blocks/mineable` | 3 | не начато |  |
| `data/minecraft/tags/painting_variant` | 1 | не начато |  |
| `data/minecraft/tags/point_of_interest_type` | 1 | не начато |  |
<!-- END:resources -->

### Java-файлы
<!-- BEGIN:java -->
Всего файлов в эталоне: 433

| Файл | Статус | Примечание |
|---|---|---|
| `JigsawPpMod.java` | не начато |  |
| `block/BeaverComputerBlock.java` | не начато |  |
| `block/BeaweedBlock.java` | не начато |  |
| `block/BlabeggBlock.java` | не начато |  |
| `block/BottleOPricelBlock.java` | не начато |  |
| `block/ChocolateBlock.java` | не начато |  |
| `block/CoalFossilBlock.java` | не начато |  |
| `block/CoproliteBlock.java` | не начато |  |
| `block/CreativeHeatSourceBlock.java` | не начато |  |
| `block/DiamondIronBlock.java` | не начато |  |
| `block/FatBlock.java` | не начато |  |
| `block/MoldBlock.java` | не начато |  |
| `block/PWHatBlock.java` | не начато |  |
| `block/PigTuffyak.java` | не начато |  |
| `block/PlateBreadBlock.java` | не начато |  |
| `block/PlateEmptyBlock.java` | не начато |  |
| `block/PoonamiBlock.java` | не начато |  |
| `block/PorkBlock.java` | не начато |  |
| `block/PsychoStoneBlock.java` | не начато |  |
| `block/RandompotBlock.java` | не начато |  |
| `block/ShitBlock.java` | не начато |  |
| `block/ThronBlock.java` | не начато |  |
| `block/crops/Beaweed.java` | не начато |  |
| `block/drist_tnt/DristTntBlock.java` | не начато |  |
| `block/drist_tnt/DristTntItemExtension.java` | не начато |  |
| `block/drist_tnt/IPoopExplosive.java` | не начато |  |
| `block/drist_tnt/PooclearTntBlock.java` | не начато |  |
| `block/drist_tnt/PooclearTntItemExtension.java` | не начато |  |
| `block/entity/FactoryHeaterBlockEntity.java` | не начато |  |
| `block/entity/LeninBustBlockEntity.java` | не начато |  |
| `block/entity/PurgenFactoryBlockEntity.java` | не начато |  |
| `block/entity/init/ModBlockEntities.java` | не начато |  |
| `block/factory_heater/FactoryHeatProducer.java` | не начато |  |
| `block/factory_heater/FactoryHeaterBlock.java` | не начато |  |
| `block/init/ItemBlockRenders.java` | не начато |  |
| `block/init/ModBlocks.java` | не начато |  |
| `block/kega/Goon.java` | не начато |  |
| `block/kega/KegaBlock.java` | не начато |  |
| `block/kega/KegaNullBlock.java` | не начато |  |
| `block/lenin_bust/LeninBustBlock.java` | не начато |  |
| `block/purgen_factory/PurgenCatalystRecipeReader.java` | не начато |  |
| `block/purgen_factory/PurgenFactoryBlock.java` | не начато |  |
| `block/purgen_factory/PurgenPiluleBuilder.java` | не начато |  |
| `block/teapot/BlackTeapotBlock.java` | не начато |  |
| `block/teapot/FarFuhrerBlock.java` | не начато |  |
| `block/teapot/RawTeapotBlock.java` | не начато |  |
| `block/teapot/TeapotBlock.java` | не начато |  |
| `block/tntpot/NuclearTeapotBlock.java` | не начато |  |
| `block/tntpot/NuclearTeapotItemExtension.java` | не начато |  |
| `block/tntpot/TntPotBlock.java` | не начато |  |
| `block/tntpot/TntPotItemExtension.java` | не начато |  |
| `block/yoba/YobaBlock.java` | не начато |  |
| `block/yoba/YobaDispenserExtension.java` | не начато |  |
| `block/yoba/YobaPoopBlock.java` | не начато |  |
| `client/gui/BeaverSODOverlay.java` | не начато |  |
| `client/gui/PoopOverlay.java` | не начато |  |
| `client/screen/FluidTankRenderer.java` | не начато |  |
| `client/screen/ModMenuTypes.java` | не начато |  |
| `client/screen/purgen_factory/PurgenFactoryMenu.java` | не начато |  |
| `client/screen/purgen_factory/PurgenFactoryScreen.java` | не начато |  |
| `compat/ElephantingCategory.java` | не начато |  |
| `compat/JEIJigsawPpModPlugin.java` | не начато |  |
| `compat/PurgenCatalystCategory.java` | не начато |  |
| `compat/PurgenFactoryCategory.java` | не начато |  |
| `config/ModServerConfigs.java` | не начато |  |
| `datagen/loot/ModBlocksLootTables.java` | не начато |  |
| `effect/BeaverSODeffect.java` | не начато |  |
| `effect/EggedEffect.java` | не начато |  |
| `effect/EmpregnationEffect.java` | не начато |  |
| `effect/MeteorismEffect.java` | не начато |  |
| `effect/PoopEffect.java` | не начато |  |
| `effect/PoopWalkingEffect.java` | не начато |  |
| `effect/PurgativeEffect.java` | не начато |  |
| `effect/PurgenManBlessingEffect.java` | не начато |  |
| `effect/RadiationEffect.java` | не начато |  |
| `effect/RandomBadEffect.java` | не начато |  |
| `effect/RandomGoodEffect.java` | не начато |  |
| `effect/RectalThrustEffect.java` | не начато |  |
| `effect/UnlevitationEffect.java` | не начато |  |
| `effect/init/ModEffects.java` | не начато |  |
| `enchantment/ModEnchantments.java` | не начато |  |
| `enchantment/PurgenArmorPiercing.java` | не начато |  |
| `entity/armor/BellyJunkModel.java` | не начато |  |
| `entity/armor/BellyModel.java` | не начато |  |
| `entity/armor/ChickMaskModel.java` | не начато |  |
| `entity/armor/ClownNoseModel.java` | не начато |  |
| `entity/armor/DoctorHelmetModel.java` | не начато |  |
| `entity/armor/GasMaskModel.java` | не начато |  |
| `entity/armor/HitlerNoseModel.java` | не начато |  |
| `entity/armor/JokerNoseModel.java` | не начато |  |
| `entity/armor/JotaroHatModel.java` | не начато |  |
| `entity/armor/JunkModel.java` | не начато |  |
| `entity/armor/MerchantMaskModel.java` | не начато |  |
| `entity/armor/OnionModel.java` | не начато |  |
| `entity/armor/SuicideVestModel.java` | не начато |  |
| `entity/armor/TeethModel.java` | не начато |  |
| `entity/armor/beaver/BeaverBodyModel.java` | не начато |  |
| `entity/armor/beaver/BeaverBootsModel.java` | не начато |  |
| `entity/armor/beaver/BeaverHatModel.java` | не начато |  |
| `entity/beaverSpider/BeaverSpiderAttackGoal.java` | не начато |  |
| `entity/beaverSpider/BeaverSpiderEntity.java` | не начато |  |
| `entity/beaverSpider/BeaverSpiderModel.java` | не начато |  |
| `entity/beaverSpider/BeaverSpiderNearestAttackableTarget.java` | не начато |  |
| `entity/beaverSpider/BeaverSpiderRenderer.java` | не начато |  |
| `entity/beaver_zombie/AbstractBeaverZombieModel.java` | не начато |  |
| `entity/beaver_zombie/AbstractBeaverZombieRenderer.java` | не начато |  |
| `entity/beaver_zombie/BeaverZombieAttackGoal.java` | не начато |  |
| `entity/beaver_zombie/BeaverZombieEatTreeGoal.java` | не начато |  |
| `entity/beaver_zombie/BeaverZombieEntity.java` | не начато |  |
| `entity/beaver_zombie/BeaverZombieGoToWoodGoal.java` | не начато |  |
| `entity/beaver_zombie/BeaverZombieModel.java` | не начато |  |
| `entity/beaver_zombie/BeaverZombieRenderer.java` | не начато |  |
| `entity/beaver_zombie/beaver_zombie_spawner/BeaverZombieSpawner.java` | не начато |  |
| `entity/beaver_zombie/beaver_zombie_spawner/BeaverZombieSpawnerModel.java` | не начато |  |
| `entity/beaver_zombie/beaver_zombie_spawner/BeaverZombieSpawnerRenderer.java` | не начато |  |
| `entity/beaver_zombie/beaver_zombie_spawner/SpawnBeaverZombieGoal.java` | не начато |  |
| `entity/blabbit/BlabbitAnimationDefinitions.java` | не начато |  |
| `entity/blabbit/BlabbitEntity.java` | не начато |  |
| `entity/blabbit/BlabbitGoals.java` | не начато |  |
| `entity/blabbit/BlabbitModel.java` | не начато |  |
| `entity/blabbit/BlabbitRenderer.java` | не начато |  |
| `entity/cursed_cow/CowTransformationHandler.java` | не начато |  |
| `entity/cursed_cow/CursedCowEntity.java` | не начато |  |
| `entity/cursed_cow/CursedCowRenderer.java` | не начато |  |
| `entity/drist_tnt/DristTntRenderer.java` | не начато |  |
| `entity/drist_tnt/PooclearTnt.java` | не начато |  |
| `entity/drist_tnt/PooclearTntRenderer.java` | не начато |  |
| `entity/drist_tnt/PrimedDristTnt.java` | не начато |  |
| `entity/emitters/AbstractEmitterEntity.java` | не начато |  |
| `entity/emitters/BrownHoleGasEmitterEntity.java` | не начато |  |
| `entity/emitters/EmitterProjectile.java` | не начато |  |
| `entity/emitters/EmitterUtils.java` | не начато |  |
| `entity/emitters/FartGasEmitterEntity.java` | не начато |  |
| `entity/emitters/GasEmitterEntity.java` | не начато |  |
| `entity/emitters/PoopGasEmitterEntity.java` | не начато |  |
| `entity/emitters/PurgativeGasEmitterEntity.java` | не начато |  |
| `entity/emitters/SmokeGasEmitterEntity.java` | не начато |  |
| `entity/gentleman/GentleManEntity.java` | не начато |  |
| `entity/gentleman/GentleManGoals.java` | не начато |  |
| `entity/gentleman/GentleManWatchingEntity.java` | не начато |  |
| `entity/gentleman/model/AbstractGentleManModel.java` | не начато |  |
| `entity/gentleman/model/AbstractGentleManRenderer.java` | не начато |  |
| `entity/gentleman/model/AbstractGentleManWatchingRenderer.java` | не начато |  |
| `entity/gentleman/model/GentleManRenderer.java` | не начато |  |
| `entity/gentleman/model/GentleManWatchingRenderer.java` | не начато |  |
| `entity/gentleman/model/GentlemanModel.java` | не начато |  |
| `entity/init/EntityRenders.java` | не начато |  |
| `entity/init/ModEntities.java` | не начато |  |
| `entity/init/ModModelLayers.java` | не начато |  |
| `entity/jetstream_chair/JetstreamChairEntity.java` | не начато |  |
| `entity/jetstream_chair/JetstreamChairItem.java` | не начато |  |
| `entity/jetstream_chair/JetstreamChairModel.java` | не начато |  |
| `entity/jetstream_chair/JetstreamChairRenderer.java` | не начато |  |
| `entity/moss_elephant/MossElephantAnimationDefinitions.java` | не начато |  |
| `entity/moss_elephant/MossElephantEntity.java` | не начато |  |
| `entity/moss_elephant/MossElephantModel.java` | не начато |  |
| `entity/moss_elephant/MossElephantRenderer.java` | не начато |  |
| `entity/plunger/PlungerModel.java` | не начато |  |
| `entity/plunger/ThrownPlungerEntity.java` | не начато |  |
| `entity/plunger/ThrownPlungerRenderer.java` | не начато |  |
| `entity/projectile/BeaverBombProjectile.java` | не начато |  |
| `entity/projectile/BeaverzookaEntity.java` | не начато |  |
| `entity/projectile/DristTntStickProjectile.java` | не начато |  |
| `entity/projectile/ExtinguisherProjectile.java` | не начато |  |
| `entity/projectile/NuclearTeapotMissileEntity.java` | не начато |  |
| `entity/projectile/PoopisEntity.java` | не начато |  |
| `entity/projectile/PoopsEntity.java` | не начато |  |
| `entity/projectile/PurgenPiluleProjectile.java` | не начато |  |
| `entity/projectile/SlonProjectile.java` | не начато |  |
| `entity/projectile/TeapotMissileEntity.java` | не начато |  |
| `entity/projectile/ThrownSweetBreadProjectile.java` | не начато |  |
| `entity/projectile/TreeProjectile.java` | не начато |  |
| `entity/projectile/floppa_missile/FloppaMissileEntity.java` | не начато |  |
| `entity/projectile/floppa_missile/FloppaMissileModel.java` | не начато |  |
| `entity/projectile/floppa_missile/FloppaMissileRenderer.java` | не начато |  |
| `entity/projectile/floppa_missile/SlonGunGreenProjectile.java` | не начато |  |
| `entity/projectile/granadeProjectiles/AbstractGrenadeProjectile.java` | не начато |  |
| `entity/projectile/granadeProjectiles/GassyGrenadeProjectile.java` | не начато |  |
| `entity/projectile/granadeProjectiles/PonosGrenadeProjectile.java` | не начато |  |
| `entity/projectile/granadeProjectiles/PurgenGrenadeProjectile.java` | не начато |  |
| `entity/projectile/granadeProjectiles/SmokeGrenadeProjectile.java` | не начато |  |
| `entity/rocket/RocketEntity.java` | не начато |  |
| `entity/rocket/RocketItem.java` | не начато |  |
| `entity/rocket/RocketModel.java` | не начато |  |
| `entity/rocket/RocketRenderer.java` | не начато |  |
| `entity/stone_beaver/StoneBeaverEntity.java` | не начато |  |
| `entity/stone_beaver/StoneBeaverGoals.java` | не начато |  |
| `entity/stone_beaver/StoneBeaverModel.java` | не начато |  |
| `entity/stone_beaver/StoneBeaverRenderer.java` | не начато |  |
| `entity/teapod/blackTeapodSpider/BlackTeapodSpider.java` | не начато |  |
| `entity/teapod/blackTeapodSpider/BlackTeapodSpiderRender.java` | не начато |  |
| `entity/teapod/rawTeapodSpider/RawTeapodSpider.java` | не начато |  |
| `entity/teapod/rawTeapodSpider/RawTeapodSpiderRender.java` | не начато |  |
| `entity/teapod/teapodSpider/TeapodAtackGoal.java` | не начато |  |
| `entity/teapod/teapodSpider/TeapodSpider.java` | не начато |  |
| `entity/teapod/teapodSpider/TeapodSpiderGoals.java` | не начато |  |
| `entity/teapod/teapodSpider/TeapodSpiderModel.java` | не начато |  |
| `entity/teapod/teapodSpider/TeapodSpiderRender.java` | не начато |  |
| `entity/tntpot/NuclearTeapotRenderer.java` | не начато |  |
| `entity/tntpot/PrimedNuclearTeapot.java` | не начато |  |
| `entity/tntpot/PrimedTntPot.java` | не начато |  |
| `entity/tntpot/TntPotRenderer.java` | не начато |  |
| `event/DamagedWithVestEvent.java` | не начато |  |
| `event/DiedWithEmpregnationEvent.java` | не начато |  |
| `event/DiedWithPurgativeEvent.java` | не начато |  |
| `event/DiedWithVestEvent.java` | не начато |  |
| `event/EntityHurtWithBeaverKnife.java` | не начато |  |
| `event/OnBottleUseEvent.java` | не начато |  |
| `event/PatchouliGiving.java` | не начато |  |
| `event/PigkaxeRecipe.java` | не начато |  |
| `event/PonosFluidInteractionHandler.java` | не начато |  |
| `event/TotemOfShitEvent.java` | не начато |  |
| `event/VestBreakEvent.java` | не начато |  |
| `event/apoocalypse/LivingEntityTickUpdate.java` | не начато |  |
| `event/init/ClientEvents.java` | не начато |  |
| `event/init/ModEventBusClientEvents.java` | не начато |  |
| `event/init/ModEventBusEvents.java` | не начато |  |
| `event/init/ModEvents.java` | не начато |  |
| `fluid/fat/FatBucketItemExtension.java` | не начато |  |
| `fluid/fat/FatFluid.java` | не начато |  |
| `fluid/fat/FatFluidBlock.java` | не начато |  |
| `fluid/fat/FatFluidType.java` | не начато |  |
| `fluid/init/ModFluidTypes.java` | не начато |  |
| `fluid/init/ModFluids.java` | не начато |  |
| `fluid/ponos/PonosBucketItemExtension.java` | не начато |  |
| `fluid/ponos/PonosFluid.java` | не начато |  |
| `fluid/ponos/PonosFluidBlock.java` | не начато |  |
| `fluid/ponos/PonosFluidType.java` | не начато |  |
| `gamerules/ModGameRules.java` | не начато |  |
| `gas/AbstractGasClass.java` | не начато |  |
| `gas/BrownHoleGasClass.java` | не начато |  |
| `gas/EffectGasClass.java` | не начато |  |
| `gas/FartGasClass.java` | не начато |  |
| `gas/PoopGasClass.java` | не начато |  |
| `gas/PurgativeGasClass.java` | не начато |  |
| `gas/SmokeGasClass.java` | не начато |  |
| `init/ModDatas.java` | не начато |  |
| `init/ModGamerules.java` | не начато |  |
| `init/ModKeyBinds.java` | не начато |  |
| `init/ModPaintings.java` | не начато |  |
| `init/ModSounds.java` | не начато |  |
| `init/ModTabs.java` | не начато |  |
| `init/ModTags.java` | не начато |  |
| `item/AdminStickItem.java` | не начато |  |
| `item/BatchSizeCardItem.java` | не начато |  |
| `item/BeaverAxeItem.java` | не начато |  |
| `item/BeaverKnifeItem.java` | не начато |  |
| `item/BeaverzookaItem.java` | не начато |  |
| `item/BeaweedDustItem.java` | не начато |  |
| `item/BeaweedNutItem.java` | не начато |  |
| `item/BeaweedScumItem.java` | не начато |  |
| `item/BeaweedSoupItem.java` | не начато |  |
| `item/BlabballItem.java` | не начато |  |
| `item/DellistItem.java` | не начато |  |
| `item/DetonatorItem.java` | не начато |  |
| `item/DiamondIronIngotItem.java` | не начато |  |
| `item/DristButtonItem.java` | не начато |  |
| `item/EggsItem.java` | не начато |  |
| `item/ElephantPickaxeItem.java` | не начато |  |
| `item/FartGunItem.java` | не начато |  |
| `item/ForkItem.java` | не начато |  |
| `item/FriedBeaweedSeedsItem.java` | не начато |  |
| `item/FriedSoupItem.java` | не начато |  |
| `item/GruelItem.java` | не начато |  |
| `item/HalfHeartOfTheSeaItem.java` | не начато |  |
| `item/HotFatItem.java` | не начато |  |
| `item/MarmosetItem.java` | не начато |  |
| `item/MoldItem.java` | не начато |  |
| `item/MossElephantPickaxeItem.java` | не начато |  |
| `item/MossElephantThumbItem.java` | не начато |  |
| `item/NutcrackerItem.java` | не начато |  |
| `item/PigkaxeItem.java` | не начато |  |
| `item/PomatoItem.java` | не начато |  |
| `item/PooPickaxeItem.java` | не начато |  |
| `item/PoopedBreadItem.java` | не начато |  |
| `item/PurgenBundleItem.java` | не начато |  |
| `item/RadioHatItem.java` | не начато |  |
| `item/SapperShovelItem.java` | не начато |  |
| `item/SawdustSoupItem.java` | не начато |  |
| `item/StrawberryElephantPickaxeItem.java` | не начато |  |
| `item/TallowItem.java` | не начато |  |
| `item/TeapotCannonItem.java` | не начато |  |
| `item/TeapotDrillItem.java` | не начато |  |
| `item/TeapotHammerItem.java` | не начато |  |
| `item/TeapotLauncherItem.java` | не начато |  |
| `item/TeapotRiffleItem.java` | не начато |  |
| `item/TotemOfShitItem.java` | не начато |  |
| `item/TreeLauncherItem.java` | не начато |  |
| `item/Tube19Item.java` | не начато |  |
| `item/UselessPieItem.java` | не начато |  |
| `item/armor/AlcoshirtItem.java` | не начато |  |
| `item/armor/BeaverItem.java` | не начато |  |
| `item/armor/BellyItem.java` | не начато |  |
| `item/armor/BellyJunkItem.java` | не начато |  |
| `item/armor/ChickMaskItem.java` | не начато |  |
| `item/armor/ClownNoseItem.java` | не начато |  |
| `item/armor/DoctorHelmetItem.java` | не начато |  |
| `item/armor/ExpectoratorItem.java` | не начато |  |
| `item/armor/GasMaskItem.java` | не начато |  |
| `item/armor/HazmatItem.java` | не начато |  |
| `item/armor/HitlerNoseItem.java` | не начато |  |
| `item/armor/JokerNoseItem.java` | не начато |  |
| `item/armor/JotaroHatItem.java` | не начато |  |
| `item/armor/JunkItem.java` | не начато |  |
| `item/armor/MerchantMaskItem.java` | не начато |  |
| `item/armor/MilitaryBootsItem.java` | не начато |  |
| `item/armor/OnionItem.java` | не начато |  |
| `item/armor/PudgeApronItem.java` | не начато |  |
| `item/armor/SlaveItem.java` | не начато |  |
| `item/armor/StrapsItem.java` | не начато |  |
| `item/armor/SuicideVestItem.java` | не начато |  |
| `item/armor/TeethItem.java` | не начато |  |
| `item/armor/UnderwearItem.java` | не начато |  |
| `item/beaver_bomb/BeaverBombItem.java` | не начато |  |
| `item/beaver_bomb/BeaverBombItemExtension.java` | не начато |  |
| `item/drist_tnt_stick/DristTntStickItem.java` | не начато |  |
| `item/drist_tnt_stick/DristTntStickItemExtension.java` | не начато |  |
| `item/extinguisher/ExtinguisherItem.java` | не начато |  |
| `item/extinguisher/ExtinguisherItemExtension.java` | не начато |  |
| `item/gas_bottle/AbstractGasBottleItem.java` | не начато |  |
| `item/gas_bottle/GasBottleDispenserExtension.java` | не начато |  |
| `item/grenades/AbstractGrenadeItem.java` | не начато |  |
| `item/grenades/GassyGrenadeItem.java` | не начато |  |
| `item/grenades/GrenadeItemExtension.java` | не начато |  |
| `item/grenades/GrenadeLauncherItem.java` | не начато |  |
| `item/grenades/PonosGrenadeItem.java` | не начато |  |
| `item/grenades/PurgenGrenadeItem.java` | не начато |  |
| `item/grenades/SmokeGrenadeItem.java` | не начато |  |
| `item/init/ModCompostableItems.java` | не начато |  |
| `item/init/ModFuels.java` | не начато |  |
| `item/init/ModItemProperties.java` | не начато |  |
| `item/init/ModItems.java` | не начато |  |
| `item/materials/FittingItem.java` | не начато |  |
| `item/materials/RadiationCatalystActivatedItem.java` | не начато |  |
| `item/materials/RadiationCatalystNonActivatedItem.java` | не начато |  |
| `item/pilule/AbstractPiluleItem.java` | не начато |  |
| `item/pilule/AdvancedPurgenPiluleItem.java` | не начато |  |
| `item/pilule/BasicPurgenPiluleItem.java` | не начато |  |
| `item/pilule/CrystalPurgenPiluleItem.java` | не начато |  |
| `item/pilule/EmptyPiluleItem.java` | не начато |  |
| `item/pilule/NuclearPurgenPiluleItem.java` | не начато |  |
| `item/pilule/PiluleItemExtension.java` | не начато |  |
| `item/plunger/PlungerItem.java` | не начато |  |
| `item/poops/PoopisItem.java` | не начато |  |
| `item/poops/PoopisItemExtension.java` | не начато |  |
| `item/poops/PoopsItem.java` | не начато |  |
| `item/poops/PoopsItemExtension.java` | не начато |  |
| `item/pspack/ArmItem.java` | не начато |  |
| `item/pspack/BeaverStaffHoneyItem.java` | не начато |  |
| `item/pspack/BeaverStaffItem.java` | не начато |  |
| `item/pspack/BeaweedCheckerItem.java` | не начато |  |
| `item/pspack/BrownCutlassItem.java` | не начато |  |
| `item/pspack/CrossItem.java` | не начато |  |
| `item/pspack/EmptyBottleItem.java` | не начато |  |
| `item/pspack/ErshikItem.java` | не начато |  |
| `item/pspack/FriendshipFanItem.java` | не начато |  |
| `item/pspack/LadleItem.java` | не начато |  |
| `item/pspack/PaddleItem.java` | не начато |  |
| `item/pspack/PirateCutlassItem.java` | не начато |  |
| `item/pspack/PizdoorItem.java` | не начато |  |
| `item/pspack/PonosCutlassItem.java` | не начато |  |
| `item/pspack/PricelRapierItem.java` | не начато |  |
| `item/pspack/RoadSignItem.java` | не начато |  |
| `item/pspack/RoseBottleItem.java` | не начато |  |
| `item/pspack/ShishkinItem.java` | не начато |  |
| `item/pspack/ShitStickItem.java` | не начато |  |
| `item/pspack/SkewerItem.java` | не начато |  |
| `item/purgen_gun/PurgenGunItem.java` | не начато |  |
| `item/purgen_gun/PurgenMachineGunItem.java` | не начато |  |
| `item/purgen_recipe_helpers/AbstractPurgenRecipeHelperItem.java` | не начато |  |
| `item/purgen_recipe_helpers/FloatToPercentsHelper.java` | не начато |  |
| `item/shit_cup/ShitCupItem.java` | не начато |  |
| `item/shit_cup/ShitCupItemExtension.java` | не начато |  |
| `item/slon_gun/SlonGunCostilItem.java` | не начато |  |
| `item/slon_gun/SlonGunGreenItem.java` | не начато |  |
| `item/slon_gun/SlonGunItem.java` | не начато |  |
| `item/sweet_bread/SweetBreadItem.java` | не начато |  |
| `item/sweet_bread/SweetBreadItemExtension.java` | не начато |  |
| `item/ut/CustomArmPoseItem.java` | не начато |  |
| `item/ut/RadiationItem.java` | не начато |  |
| `mixin/LivingEntityCanStandOnFluidMixin.java` | не начато |  |
| `mixin/ShearsDispenserItemBehaviorMixin.java` | не начато |  |
| `mixin/client/FogRendererMixin.java` | не начато |  |
| `mixin/client/LevelRendererMixin.java` | не начато |  |
| `mixin/client/PlayerRendererMixin.java` | не начато |  |
| `networking/ModMessages.java` | не начато |  |
| `networking/packet/FluidSyncS2CPacket.java` | не начато |  |
| `networking/packet/SyncRocketDataPacket.java` | не начато |  |
| `particles/FartCloudParticle.java` | не начато |  |
| `particles/FlyParticle.java` | не начато |  |
| `particles/KegaBoomParticle.java` | не начато |  |
| `particles/ModParticleTypes.java` | не начато |  |
| `particles/ModParticles.java` | не начато |  |
| `particles/PigCloudParticle.java` | не начато |  |
| `particles/PoopBubbleParticle.java` | не начато |  |
| `particles/PoopCloudParticle.java` | не начато |  |
| `particles/PoopParticle.java` | не начато |  |
| `particles/PurgativeCloudParticle.java` | не начато |  |
| `poi_types/ModPoiType.java` | не начато |  |
| `poi_types/ModPoiTypes.java` | не начато |  |
| `potion/ModPotions.java` | не начато |  |
| `procedures/ExtinguisherProjectileParticle.java` | не начато |  |
| `procedures/ExtinguisherUse.java` | не начато |  |
| `procedures/FloppaMissileEntityFallsProcedure.java` | не начато |  |
| `procedures/FloppaWashbowlRightclickedProcedure.java` | не начато |  |
| `procedures/Honk.java` | не начато |  |
| `procedures/Pair.java` | не начато |  |
| `procedures/radio/IRadioActivatable.java` | не начато |  |
| `procedures/radio/RadioUtils.java` | не начато |  |
| `procedures/ut/Carbonise.java` | не начато |  |
| `procedures/ut/DristExplosion.java` | не начато |  |
| `procedures/ut/FireClear.java` | не начато |  |
| `procedures/ut/GrenadeFinder.java` | не начато |  |
| `procedures/ut/IPoopProtective.java` | не начато |  |
| `procedures/ut/IsBiomeHotProcedure.java` | не начато |  |
| `procedures/ut/IsInPoopOrPoopRain.java` | не начато |  |
| `procedures/ut/Mossify.java` | не начато |  |
| `procedures/ut/MouseUtil.java` | не начато |  |
| `procedures/ut/NuclearShroom.java` | не начато |  |
| `procedures/ut/PiluleStyles.java` | не начато |  |
| `procedures/ut/PonosClear.java` | не начато |  |
| `procedures/ut/PoopProtectionArmorConditions.java` | не начато |  |
| `procedures/ut/PurgenApocalypseUtils.java` | не начато |  |
| `procedures/ut/PurgenPiluleFinder.java` | не начато |  |
| `procedures/ut/RegistriesGoon.java` | не начато |  |
| `procedures/ut/TeapotExplosion.java` | не начато |  |
| `procedures/ut/TreeSaplingFinder.java` | не начато |  |
| `procedures/ut/Washing.java` | не начато |  |
| `recipe/ElephantingRecipe.java` | не начато |  |
| `recipe/ModRecipes.java` | не начато |  |
| `recipe/ParsePotion.java` | не начато |  |
| `recipe/PurgenCatalystRecipe.java` | не начато |  |
| `recipe/PurgenFactoryRecipe.java` | не начато |  |
<!-- END:java -->
