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
| `victim` | UUID | `BeaverStaffItem.setVictim` | `BeaverStaffItem.victim` | нет → `null` (NPE оригинала исправлен, см. баги) | `jigsaw_pp:victim` |
| `jigsaw_pp:pilules` | список стаков | `PurgenBundleItem` | он же | ключа нет | `jigsaw_pp:pilules` (значение `BundleContents`) |
| `patchouli:book` | строка | `PatchouliGiving` | Patchouli | — | компонент Patchouli через `PatchouliAPI.getBookStack` |
| `EntityTag` (спавн из предмета) | — | — | `RocketItem`, `JetstreamChairItem` | — | `EntityType.createDefaultStackConfig` (компонент `entity_data`) |

Не NBT стака (остались `getPersistentData` сущностей, без изменений): `fused`, `fall_rocket`, `rocket_counter1` (`RocketEntity`), `counter1`, `counter2` (`JetstreamChairEntity`), `health_d`, `health_i` и т. п.

Проверка складывания: значения компонентов участвуют в `equals`, поэтому стаки с разными значениями не складываются, с одинаковыми — складываются; `BundleContents` сравнивает стаки по содержимому.

## Баги оригинала

<!-- не чинить молча; исключение — то, что роняет игру на 1.21.1 -->
- **Чтение NBT создавало пустой тег.** `getOrCreateTag()` в «читающих» местах (`AbstractPiluleItem#purity`, тултип, `comparePilules`, `PurgenPiluleBuilder` и др.) вешал на стак пустой `{}`; стак с `{}` не складывался со стаком без тега. У компонентов чтение побочных эффектов не имеет, воспроизвести «пустой тег» нечем — это единственное отличие в складывании (стаки с разными значениями по-прежнему не складываются, с одинаковыми — складываются).
- **`BeaverStaffItem#victim`** при неустановленной жертве: `CompoundTag#getUUID` бросал `NullPointerException` (задача сервера падала с ошибкой в логе; на клиенте при этом звучал рёв). **Исправлено по решению владельца:** `victim` возвращает `null`, если жертва не отмечена или её нет в мире; бобры вокруг получают `setTarget(null)` — так же, как в 1.20.1 при исчезнувшей жертве (частицы и рёв как обычно). Приведение к `LivingEntity` заменено на проверку типа. Тест: GameTest `beaverStaffVictim` (оба посоха: без жертвы, живая жертва, исчезнувшая жертва); на старом коде падает с NPE.
- **`EntityHurtWithBeaverKnife`** пишет компонент в `ItemStack.EMPTY`, если атакующий не `LivingEntity` (в 1.20.1 так же создавался тег у общего `EMPTY`). Не исправлено.
- **Ресурсы, дающие предупреждения в логе (как и в 1.20.1).** По решению владельца модели `gay`, `kega`, `beaweed age=5` пока не менялись. Что видит игрок — выведено из файлов моделей (совпадают с 1.20.1 побайтно), кода загрузчика моделей 1.21.1 (`BlockModel#resolveParents`, `ModelBakery`) и строк `WARN` в `run/logs/latest.log`; **глазами не проверялось**.
  - `gay` (`RadiationItem`, стопка 14, радиация в инвентаре): нет `models/item/gay.json`, нет текстуры, нет строки в `lang`. Игрок видит фиолетово-чёрный куб «нет модели» в слоте, в руке и на земле, а название — ключом `item.jigsaw_pp.gay`. Ни во вкладке творчества, ни в рецептах или луте предмета нет: получить можно только `/give`. Предложение: если предмет нужен — автор даёт текстуру, добавить `models/item/gay.json` (`item/generated`) и имена en/ru; если это заготовка — оставить как есть, игрокам он недоступен.
  - `kega`: `models/block/kega.json` начинается с `"parent": "kega"` (= `minecraft:kega`, файла нет; в логе `Unable to load model: 'minecraft:kega'`). Загрузчик подставляет вместо родителя встроенную «пустую» модель. Но у `kega` свои элементы, текстуры и полный блок `display` (gui, руки, земля, рамка), поэтому брать у родителя нечего: бочонок в мире и в инвентаре выглядит как задумано, отличие — только строка в логе. Предложение: удалить строку `"parent": "kega"` (как в `kega_null.json`, где её нет при той же модели); видимых изменений не будет.
  - `beaweed`: в `blockstates/beaweed.json` есть вариант `age=5` → `jigsaw_pp:block/pig_tuffyak`, а у блока свойство `AGE_4` (0–4). Вариант отбрасывается при загрузке (`Unknown value: '5'`). У стадий 0–4 свои модели, игрок разницы не видит. Предложение: удалить строку `age=5`; видимых изменений не будет.
  - `sapper_shovel` (`"particle": "anvil_top"` → `minecraft:anvil_top` вместо `minecraft:block/anvil_top`) и `brown_cutlass` (`"particle": "jigsaw_pp:item//brown_cutlass"`, двойной слэш): в логе `Missing textures in model`. Иконка и предмет в руке рисуются своими слоями; частицы, которые берут текстуру `particle` (поломка предмета), будут фиолетово-чёрными. Не исправлено.
  - Ещё (не трогалось): у жидкостных блоков `ponos_fluid_block`/`fat_fluid_block` нет blockstate-файлов (на рендер жидкостей не влияет); в `textures/block` лежат `drist_ponos_still - Copy.png` и `drist_ponos_flow - Copy.png` (пробелы в пути — игра их игнорирует).
- **Сеть `purgen_factory`:** `toNetwork` писал `purity`/`additionalTime` через `writeFloat`, а `fromNetwork` читал `readInt` — клиент на выделенном сервере получал мусорные числа (например, purity 60 → 1114636288; видно только в JEI). **Исправлено по решению владельца:** обе стороны пишут и читают `int` (поля рецепта — `int`). Тест: GameTest `purgenFactoryRecipeNetworkCodec` (все рецепты фабрики: кодирование → декодирование, все поля равны, байты прочитаны ровно); на старом коде — 8 расхождений.
- **`BeehiveBlockEntity`-наследник `LeninBustBlockEntity`** хранит пчёл в своём списке и не сохранял его в NBT: пчёлы в бюсте терялись при выгрузке чанка. **Исправлено по решению владельца:** `saveAdditional`/`loadAdditional` пишут свой список и цветок в формате `BeehiveBlockEntity` 1.20.1 (`Bees`: `EntityData`/`TicksInHive`/`MinOccupationTicks`, `FlowerPos` — ключи из констант самого класса), отдельно от ванильных `bees`/`flower_pos` суперкласса (его список здесь не используется и всегда пуст). Тест: GameTest `leninBustKeepsBees` (2 пчелы → сохранение → загрузка в новый BE → тот же NBT, выпускаются обе пчелы со своим цветком); на старом коде сохраняется 0 пчёл. **Не тронуто (не входило в решение):** `isFull()` / `getOccupantCount()` смотрят на пустой список суперкласса — бюст для пчёл никогда не «полон», в предмет при разрушении пчёлы не попадают (как в 1.20.1).
- **`purgen_armor_piercing` на столе зачарования.** В 1.20.1 категория была `BOW`, а `canEnchant` — только `PurgenGunItem`: стол предлагал чары для **луков** (где они ничего не делают), наковальня — только для пушек. В 1.21 «предлагается на столе» = `primary_items ⊂ supported_items`, такое расхождение данными не выражается. Перенесено: `supported_items` = пушки, на столе — книги (как и раньше); луки больше не получают бесполезные чары. **Решение владельца:** оставить так — только пургеновые пушки и книги.

- **Взрывчайник (`tntpot`) почти не давал цепной реакции.** `PrimedTntPot#explode` взрывался в `getOnPos()` — в углу блока *под* чайником (целые координаты), так что взрыв силы 4 уходил в землю, а соседние взрывчайники (сопротивление взрыву 10) в основном оставались целыми. Так было и в 1.20.1 (в git оригинала взрыв всегда шёл через `getOnPos`; ванильная строка от сущности закомментирована). **Исправлено по отчёту плейтеста 22.12** («у чайной бомбы нет цепной реакции», «чайный динамит в кластере не взрывается»): взрыв теперь из самой сущности (`getX(), getY(0.0625), getZ()`, как у ванильного `PrimedTnt`), дождь чайников вокруг — как был, из `getOnPos()`. Тесты: `tntpotChainReaction` (слой 3×3 на земле, поджечь середину → не остаётся ни одного; на старом коде оставалось 5 из 8), `tntpotRingIsPrimed` и `nuclearTeapotRingIsPrimed` (взрыв силы 4 среди 8 блоков → все 8 разрушены и подожжены через `wasExploded`; механизм поджига и в порте, и в оригинале работал, не хватало силы у самого взрыва).

## Непереносимое / отложенное

- **`paddle` и `arm`: рецепт давал 2 штуки нештабелируемого предмета** (`stacksTo(1)`). Forge 1.20.1 не проверял `count` и выдавал «перестак» из 2 предметов; `minecraft:crafting_shaped` 1.21 читает результат через `ItemStack.STRICT_CODEC` и такой рецепт не загружает. Решение владельца: давать 2, как в 1.20.1. Сделан тип `jigsaw_pp:crafting_shaped_overstack` (`recipe/ShapedOverstackRecipe`): это `ShapedRecipe` (тип рецепта `minecraft:crafting`), отличие одно — `result` читается `ItemStack.CODEC` (count 1..99 без сверки с размером стопки). Рецепты снова `count: 2`. Новый ID в реестре `recipe_serializer`. Проверено GameTest `overstackCraftingRecipes`: взять мышью и разложить — 2 предмета в 2 ячейки; закрыть стол с ними на курсоре — 2 в 2 ячейки; автокрафтер в сундук — 2 ячейки по 1, на землю — один ItemEntity со стопкой 2 (при подборе раскладывается). **Отличие от 1.20.1 — shift-клик:** в 1.20.1 оба предмета ложились в одну ячейку стопкой 2; в 1.21 ванильный `moveItemStackTo` кладёт в пустую ячейку не больше размера стопки, а остаток результата `CraftingMenu.quickMoveStack` выбрасывает игроку под ноги — 1 в инвентарь, 1 на землю рядом (подбирается через 2 с).
- **`patchouli:shapeless_book_recipe`** в Patchouli 1.21.1 удалён. Рецепт книги — ванильный `crafting_shapeless` с результатом `patchouli:guide_book` и компонентом `patchouli:book = jigsaw_pp:kapital` (те же ингредиенты), под условием `neoforge:mod_loaded patchouli` (без Patchouli рецепт и раньше не загружался, только с ошибкой в логе).
- **Конфиг Forge `zombieBabyChance`/`zombieBaseSummonChance`** в NeoForge 21.1 отсутствует: `BeaverZombieEntity` использует значения по умолчанию Forge (0.05 и 0.1).
- **`ForgeEventFactory.onBucketUse` (FillBucketEvent)** в NeoForge 21.1 удалён: `ShitCupItem`, `AbstractGasBottleItem` ведут себя так, будто ни один слушатель не вмешался (как без других модов в 1.20.1).
- **Цвет частицы `ENTITY_EFFECT` у газов.** В 1.20.1 цвет брался из скорости частицы (у эмиттеров ≈ гаусс×0.01, т. е. почти чёрный); в 1.21 цвет — часть опции. Задан чёрный `ColorParticleOption`.
- **Отступы пассажиров.** `getPassengersRidingOffset`/`getMyRidingOffset` (1.20.1) заменены точками крепления (1.20.2). Для транспорта мода (ракета, кресло, пауки) позиция пересчитана так, чтобы совпадать с 1.20.1 для игрока, скелета, зомби, чешуйницы, эндермита и бобра-зомби; для прочих пассажиров 1.21 использует свои точки крепления, точного совпадения с 1.20.1 нет.
- **`MeleeAttackGoal`**: в 1.21 атака проверяется пересечением хитбоксов и прямой видимостью. Для мобов мода сохранена проверка 1.20.1 (квадрат дистанции и `getAttackReachSqr`, без проверки видимости) — `procedures/ut/LegacyMeleeAttackGoal`. Порог пересчёта пути в `tick()` теперь считается по обычной, а не «воспринимаемой» дистанции (поля приватные).

## Результаты проверки

Последний полный прогон — 21.12.2026, после исправлений по решениям владельца (коммиты `52637e7`…).

| Проверка | Результат |
|---|---|
| После плейтеста 29.12: GameTests | **25/25** (+7 из `FactoryTests`: `factoryBrewsEggPurgen`, `emptyFactoryIdle`, `factoryMatrixRecipes` (9 наборов еды/рецептов/катализатора), `factoryWaitsForOutput`, `factoryOnFireFinishes`, `plateSweetBread`, `fartGasOwnerPerEmitter`); `runServer` — Done |
| После плейтеста 22.12: GameTests | **18/18** (+6 из `PlaytestReportTests`: `fatDoesNotCrash`, `tntpotChainReaction`, `tntpotRingIsPrimed`, `nuclearTeapotRingIsPrimed`, `leninReleasesBees`, `leninBeeCycle`) |
| После плейтеста 22.12: `runClientTest` с `run/jigsaw_probe.txt` | жир и оверлей проверены, снимки кадра игры в `run/screenshots/probe_*.png` |
| `./gradlew clean build --no-build-cache` | BUILD SUCCESSFUL, `build/libs/jigsawPP-Beta-0.3x.jar`; классов GameTest в jar нет, `ShapedOverstackRecipe` и рецепты есть |
| Сверка реестров (`tools/registry_ids.py`, эталон vs порт) | разница: добавлены `armor_material` ×23, `data_component_type` ×15 (объяснено выше) и `recipe_serializer` `crafting_shaped_overstack` (рецепты paddle/arm, решение владельца); items 195, blocks 40, entities 45, effects 13, potions 10, sounds 18, particles 8, fluids 4/2, BE 2, menu 1, paintings 12, enchantments 1, gamerules 4 |
| Число JSON по категориям | рецепты 194 = 194 (+8 отключённых `.json.d` = 8), лут 7 = 7, biome modifiers 6 = 6, теги `forge` 7 → 4 `c` + 3 ванильных; добавлены теги meat, enchantable/*, undead, arthropod, non_treasure, enchantable/purgen_gun; 12 картин и 1 чары — новые JSON |
| GameTests (`runGameTestServer`) | **12/12**: `itemsSaveAndLoad` (195), `piluleStacking`, `blocksPlaceAndBreak` (40), `entitiesLiveAndSave` (45), `effectsApplyAndTick` (13), `customRecipes`, `piluleEffects`, `purgenFactoryCycle`, `overstackCraftingRecipes`, `beaverStaffVictim`, `purgenFactoryRecipeNetworkCodec`, `leninBustKeepsBees`. Тесты трёх исправленных багов на старом коде падали (NPE посоха; 8 расхождений кодека; 0 сохранённых пчёл) |
| `runServer` (JEI+Patchouli) | `Done (0.879s)`, остановка без ошибок; ошибок и предупреждений `jigsaw_pp` в логе нет |
| Варианты запуска сервера (этап 4, до исправлений) | без опциональных модов — Done, 0 ошибок; с Create 6.0.11 — Done, 2999 рецептов; с Better Combat 2.4.0 — Done. После исправлений не повторялись (изменения их не касаются: рецепт, посох, кодек, бюст) |
| `runClientTest` (JEI+Patchouli) | клиент загрузил мир `porttest`, игрок вошёл; JEI-проверка из тестового набора (`gametest/client/PortCheckJeiPlugin`): `paddle_recipe` и `arm` находятся по результату, слот результата показывает `paddle x2` и `arm x2`. Новых ошибок нет; в логе те же предупреждения, что и до исправлений: ресурсы оригинала (см. «Баги оригинала») и 23 × `ClientRecipeBook: Unknown recipe category` — ровно рецепты трёх своих типов мода (5 + 13 + 5), у которых нет категории книги рецептов (на JEI не влияет). Как всё выглядит, глазами **не проверено** (см. TESTING.md) |
| Ошибки ресурсов `jigsaw_pp` в логах | исправлены 3 ошибки рецептов (kapital, paddle, arm); без Create и в текущих запусках ошибок рецептов нет; в варианте с Create (этап 4) не загружается `purgen_factory/milk/tomato_purgen` — условия те же, что в 1.20.1 (Create + непустой `c:foods/tomato`), а ингредиент `farmersdelight:tomato` есть только с Farmer's Delight; предупреждения моделей — баги оригинала (см. выше) |

## Плейтест 29.12.2026 (отчёт владельца, первый jar `port-1.21.1-beta1`)

| Жалоба | Что нашлось | Что сделано |
|---|---|---|
| Кристальная пилюля из пурген-пушки попадает в моба — клиента выкидывает с сервера (crash report: `ClassCastException LocalPlayer → ServerPlayer` в Backpacked `KillMobChallenge`, из `FartGasClass.gasApplyEffect`) | **Баг оригинала** (в 1.20.1 тот же код). У каждого вида газа один общий статический объект (`FartGasEmitterEntity.DEFAULT_GAS` и т. п.) на все облака, и клиента, и сервера. `GasEmitterEntity#setOwner` записывал владельца в этот общий объект; эффект метеоризма на клиенте создаёт клиентское облако с владельцем `LocalPlayer`, и серверный газ потом наносил урон «от» клиентского игрока. Backpacked при смерти моба приводит виновника к `ServerPlayer` — падение. Без такого мода — неверный виновник (другой игрок или клиентский объект). | `AbstractGasClass#gasApplyEffect(entity, owner)`: облако передаёт своего владельца, общий газ больше не меняется; `FartGasClass` берёт владельца из облака и только из того же мира; `MeteorismEffect` создаёт облако только на сервере. GameTest `fartGasOwnerPerEmitter`. |
| Фабрика пургена не варит, хотя всё есть; свистит всегда | Три причины. 1) **Ошибка порта:** `AbstractPiluleItem.comparePilules` сравнивал `Integer` из `getOrDefault` через `!=` (в 1.20.1 был `int` из `getInt`), так что пилюли с purity/duration_buff вне −128…127 никогда не совпадали. 2) **Баг оригинала:** у каждой пилюли случайная purity (`buildFromRandom_4`), поэтому вторая партия почти никогда не ложится к первой; фабрика доходила до конца, не могла выложить, сбрасывала прогресс и начинала заново — бесконечный свист, новые пилюли не появляются, ничего не тратится (воспроизведено: `factoryMatrixRecipes` — во всех 9 фабриках по 1 пилюле за 700 тиков). 3) **Баг оригинала:** `progress += (int)(5 × тепло)` — на огне и огне душ (0,1) это 0, фабрика свистит вечно. | 1) сравнение по значению. 2) готовая партия ждёт: прогресс стоит на максимуме, свиста нет, раз в 10 тиков фабрика пробует выложить; как только выход забрали — пилюля появляется и тратятся ингредиенты (`factoryWaitsForOutput`). Ожидание не сохраняется в мир: после перезагрузки партия варится заново. 3) дробная часть прогресса копится между тиками: огонь — 1560 тиков (`factoryOnFireFinishes`). Изменения поведения 2) и 3) — по отчёту. «Свистит, когда нет ингредиентов» в чистом виде не воспроизведено: пустая фабрика не работает (`emptyFactoryIdle`); свист без новых пилюль объясняется 2) и 3). |
| Описание ракеты (англ.): poops → baby villager, указать, что нужно приседать | — | `en_us.json` `item.jigsaw_pp.rocket.desc1..3`: «Sneak and use a baby villager named <x,z>…», «Sneak and use any TNT…», «Sneak and use a nametag…». Русский текст не менялся. |
| Тарелка: ПКМ — сладкий хлеб на тарелку, ПКМ — забрать | Новое (в оригинале тарелки только ставятся и надеваются на голову). | Решение владельца: класть только со сладким хлебом в руке (тратится 1, в творческом нет), забирать пустой рукой (хлеб в руку); звуки ванильные — `item_frame.add_item` и `item.pickup`. `PlateEmptyBlock#useItemOn`, `PlateBreadBlock#useWithoutItem`; `plateSweetBread`. |
| Пупис: дроп 20 % | — | Решение владельца: оставить как в оригинале. |

## Плейтест 22.12.2026 (отчёт владельца)

| Жалоба | Что нашлось | Что сделано |
|---|---|---|
| ГУИ «говняного экрана» без прозрачности | **Ошибка порта.** `PoopOverlay` рисовал текстуру, полагаясь на смешивание (blend), которое в 1.20.1 оставлял включённым ванильный HUD; в 1.21 каждый слой включает его сам (`Gui#renderTextureOverlay`). Снимок кадра игры до правки — сплошной коричневый экран с «дырами» глаз и рта; после — края и фон прозрачные. | `enableBlend` / `defaultBlendFunc` / `disableBlend` вокруг `blit`. Проверено `runClientTest` + `PlaytestClientProbe` (снимки `run/screenshots/probe_poop_overlay.png`). |
| У чайной бомбы нет цепной реакции; чайный динамит в кластере не взрывается | **Поведение оригинала** (см. «Баги оригинала»): взрыв из-под чайника. | Исправлено по отчёту, 3 GameTest. |
| Пуписы дропаются при взрыве | **Так в оригинале:** `PoopisEntity#hit` после взрыва с шансом 20 % (`Math.random() < 0.2`) кладёт на место попадания предмет `poopis` (у `PoopsEntity` то же для `poops`). Проба: 10 выстрелов в пол — 3 предмета; снаряд после попадания исчезает. | Не менялось — ждёт решения: убрать выпадение или оставить 20 %. |
| Ленин поедает пчёл | Не воспроизведено. GameTest `leninBeeCycle`: пчела с домом в бюсте только на ванильном ИИ ночью залетает (тик 17), днём вылетает через 601 тик; `leninReleasesBees`: впущенная днём — через 602 тика. Пчёлы не выходят, пока ночь или дождь, и пока блок перед лицом бюста твёрдый (как у улья: выход только спереди); в бюсте не больше 3, сохранение исправлено ранее (`51e8144`). | Не менялось — нужны подробности: время суток, что стоит перед бюстом, сколько ждали, сборка jar. |
| При окунании в жир крашится игра | Не воспроизведено. GameTest `fatDoesNotCrash` (зомби, игрок, предмет в жире), клиент `runClientTest` + `PlaytestClientProbe`: игрок в выживании в источниках жира с головой, прыжки; падение с 12 блоков в текущий жир, бег, присед, прыжки — падений и исключений нет, туман жира рисуется. | Не менялось — нужен crash report (`crash-reports/crash-*.txt`) или `logs/latest.log` и список модов. |

## Чеклист

### Сводка
<!-- BEGIN:summary -->
| Статус | Пунктов |
|---|---|
| компилируется | 550 |
| перенесено в датапак | 13 |
| проверено в игре | 320 |
| удалено (см. причину) | 9 |
<!-- END:summary -->

### Реестры
<!-- BEGIN:registry -->
| Реестр | ID | Статус | Примечание |
|---|---|---|---|
| block | `beaver_computer` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `beaweed` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `beaweed_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `blabegg` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `black_teapot` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `bottle_o_pricel` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `chocolate_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `coal_fossil` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `coprolite` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `creative_heat_source` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `diamond_iron_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `drist_tnt` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `factory_heater` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `farfuhrer` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `fat_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `fat_fluid_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `kega` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `kega_null` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `lenin_bust` | проверено в игре | GameTest `blocksPlaceAndBreak`, `leninBustKeepsBees` (пчёлы переживают сохранение/загрузку); ножницы/раздатчик не проверялись |
| block | `mold_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `nuclear_teapot` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `pig_tuffyak` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `plate_bread` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `plate_empty` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `ponos_fluid_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `pooclear_tnt` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `poonami` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `pooped_bricks` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `pork_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `psycho_stone` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `purgen_factory` | проверено в игре | GameTest `purgenFactoryCycle`: полный цикл крафта, capabilities со всех сторон, сохранение/загрузка |
| block | `pw_hat` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `randompot` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `raw_teapot` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `shit_block` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `teapot` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `thron` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `tntpot` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `yoba` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block | `yoba_poop` | проверено в игре | GameTest `blocksPlaceAndBreak`: установка, разрушение, дроп; взаимодействие с блоком не проверялось |
| block_entity_type | `lenin_bust_be` | проверено в игре | GameTest `purgenFactoryCycle` / `leninBustKeepsBees`: работа и сохранение/загрузка |
| block_entity_type | `purgen_factory_be` | проверено в игре | GameTest `purgenFactoryCycle` / `leninBustKeepsBees`: работа и сохранение/загрузка |
| creative_mode_tab | `jigsaw_tab` | компилируется |  |
| enchantment | `purgen_armor_piercing` | перенесено в датапак | data/jigsaw_pp/enchantment/purgen_armor_piercing.json |
| entity_type | `abstract_emitter` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `beaver_bomb` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `beaver_spider` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `beaverzooka_entity` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `blabbit` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `black_teapod_spider` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `brownhole_gas_emitter` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `cursed_cow` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `drist_tnt` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `drist_tnt_stick` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `emitter_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `exitnguisher_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `fart_gas_emitter` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `floppa_missile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `gas_emitter` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `gassy_grenade_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `gentleman` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `gentleman_watching` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `jetstream_chair` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `moss_elephant` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `nuclear_teapot` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `nuclear_teapot_missile_entity` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `plunger` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `ponos_grenade_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `pooclear_tnt` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `poop_gas_emitter` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `poopis` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `poops` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `purgative_gas_emitter` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `purgen_grenade_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `purgen_pilule_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `raw_teapod_spider` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `rocket` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `slon_gun_green_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `slon_gun_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `smoke_gas_emitter` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `smoke_grenade_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `stone_beaver` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `sweet_bread` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `teapod_spider` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `teapot_missile_entity` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `tntpot` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `tree_projectile` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `zombie_beaver` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| entity_type | `zombie_beaver_spawner` | проверено в игре | GameTest `entitiesLiveAndSave`: спавн, 100 тиков без исключений, сохранение/загрузка; поведение и модель не проверялись |
| fluid | `fat` | компилируется |  |
| fluid | `flowing_fat` | компилируется |  |
| fluid | `flowing_ponos` | компилируется |  |
| fluid | `ponos` | компилируется |  |
| fluid_type | `fat` | компилируется |  |
| fluid_type | `ponos` | компилируется |  |
| gamerule | `apoocalypse` | компилируется |  |
| gamerule | `jigsaw_pp_purgen_enviroment` | компилируется |  |
| gamerule | `poonamiSpeed` | компилируется |  |
| gamerule | `removePoonami` | компилируется | проверить вручную (TESTING.md §5) |
| item | `admin_stick` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `advanced_purgen_pilule` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `alcoshirt` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `arm` | проверено в игре | GameTest `overstackCraftingRecipes`: крафт 2 шт. (стол, shift-клик, автокрафтер) + `itemsSaveAndLoad`; использование не проверялось |
| item | `basic_purgen_pilule` | проверено в игре | GameTest `piluleEffects` (съесть: Purgative 200+duration_buff), `piluleStacking`, `itemsSaveAndLoad` |
| item | `batch_size_card` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_ammo` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_axe` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_bomb` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_boots` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_chestplate` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_computer` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_helmet` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_knife` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_spider_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaver_staff` | проверено в игре | GameTest `beaverStaffVictim`: ПКМ без жертвы / с живой / с исчезнувшей жертвой + `itemsSaveAndLoad` |
| item | `beaver_staff_honey` | проверено в игре | GameTest `beaverStaffVictim`: ПКМ без жертвы / с живой / с исчезнувшей жертвой + `itemsSaveAndLoad` |
| item | `beaverzooka` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaweed_block` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaweed_checker` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaweed_dust` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaweed_nut` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaweed_plate` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaweed_scum` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaweed_seeds` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `beaweed_soup` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `belly` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `bellyjunk` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `big_nuclear_teapot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `big_teapot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `blabball` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `blabbit_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `blabegg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `black_teapod_spider_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `black_teapot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `bottle_o_pricel` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `brown_cutlass` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `carrot_coil` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `chick_mask` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `chocolate_block` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `clown_nose` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `coal_fossil` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `coprolite` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `creative_heat_source` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `cross` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `crystal_purgen_pilule` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `cursed_cow_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `dellist` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `detonator` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `diamond_iron_block` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `diamond_iron_ingot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `doctor_helmet` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `drist_button` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `drist_tnt` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `drist_tnt_stick` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `eggs` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `elephant_pickaxe` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `empty_bottle` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `empty_pilule` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `empty_rocket` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `ershik` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `expectorator` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `extinguisher` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `factory_heater` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `farfuhrer` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `fart_bottle` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `fart_gun` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `fat_block` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `fat_bucket` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `fitting` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `fork` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `fried_beaweed_seeds` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `fried_soup` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `friendship_fan` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `gas_mask_helmet` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `gassy_smoke_grenade` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `gassy_smoke_grenade_empty` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `gay` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `grenade_launcher` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `gruel` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `half_heart_of_the_sea` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `hazmat_boots` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `hazmat_chestplate` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `hazmat_helmet` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `hazmat_leggings` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `hitler_nose` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `hot_fat` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `jetstream_chair` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `joker_nose` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `jotaro_hat` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `junk` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `kega` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `kega_null` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `ladle` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `lenin_bust` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `marmoset` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `merchant_mask` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `military_boots` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `mold` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `mold_block` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `moss_elephant_pickaxe` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `moss_elephant_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `moss_elephant_thumb` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `nuclear_purgen_pilule` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `nuclear_teapot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `nutcracker` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `onion` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `paddle` | проверено в игре | GameTest `overstackCraftingRecipes`: крафт 2 шт. (стол, shift-клик, автокрафтер) + `itemsSaveAndLoad`; использование не проверялось |
| item | `pig_tuffyak` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pigkaxe` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pirate_cutlass` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pizdoor` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `plate_bread` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `plate_empty` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `plunger` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pomato` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `ponos_bucket` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `ponos_cutlass` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `ponos_smoke_grenade` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `ponos_smoke_grenade_empty` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `poo_pickaxe` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pooclear_tnt` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `poonami` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `poop_bottle` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pooped_bread` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pooped_bricks` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `poopis` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `poops` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pork_block` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `prh_clock` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `prh_purity` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `prh_tnt` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pricel_rapier` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `psycho_stone` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pudge_apron` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `purgen_bundle` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `purgen_factory` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `purgen_factory_big_thumb` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `purgen_gun` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `purgen_machine_gun` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `purgen_smoke_grenade` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `purgen_smoke_grenade_empty` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `pw_hat` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `radiation_catalyst_activated` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `radiation_catalyst_non_activated` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `radio_hat` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `randompot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `raw_teapod_spider_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `raw_teapot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `road_sign` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `rocket` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `rose_bottle` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `sapper_shovel` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `sawdust_soup` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `shishkin` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `shit_block` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `shit_cup` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `shit_stick` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `skewer` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `slave_boots` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `slave_chestplate` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `slave_helmet` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `slave_leggings` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `slon_gun` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `slon_gun_green` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `slongun_costil` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `smart_beaweed_plate` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `smoke_smoke_grenade` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `smoke_smoke_grenade_empty` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `stone_beaver_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `straps` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `strawberry_elephant_pickaxe` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `suicide_vest` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `sweet_bread` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `tallow` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `teapod_spider_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `teapot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `teapot_cannon` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `teapot_drill` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `teapot_hammer` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `teapot_launcher` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `teapot_rifle` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `teeth` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `thron` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `tntpot` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `totem_of_shit` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `tree_launcher` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `tube_19` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `underwear` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `unfueled_rocket` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `useless_pie` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `yoba` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `yoba_poop` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `zombie_beaver_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| item | `zombie_beaver_spawner_spawn_egg` | проверено в игре | GameTest `itemsSaveAndLoad`: регистрация, стак с компонентами мода сохраняется/загружается; использование предмета не проверялось |
| menu | `purgen_factory_menu` | компилируется |  |
| mob_effect | `bvsod` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `egged` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `empregnation` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `meteorism` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `poop` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `poop_walking` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `purgative` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `purgenman_blessing` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `radiation` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `random_bad_effect` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `random_good_effect` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `rectal_thrust` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| mob_effect | `unlevitation` | проверено в игре | GameTest `effectsApplyAndTick`: наложение и тики без исключений; видимые последствия не проверялись |
| painting_variant | `avebread` | перенесено в датапак |  |
| painting_variant | `balls` | перенесено в датапак |  |
| painting_variant | `beavernazi` | перенесено в датапак |  |
| painting_variant | `blabbit` | перенесено в датапак |  |
| painting_variant | `ded` | перенесено в датапак |  |
| painting_variant | `dedsad` | перенесено в датапак |  |
| painting_variant | `dristpunk2` | перенесено в датапак |  |
| painting_variant | `pag` | перенесено в датапак |  |
| painting_variant | `potsight` | перенесено в датапак |  |
| painting_variant | `pug` | перенесено в датапак |  |
| painting_variant | `slonik` | перенесено в датапак |  |
| painting_variant | `svyatostrun` | перенесено в датапак |  |
| particle_type | `fart_cloud` | компилируется |  |
| particle_type | `fly` | компилируется |  |
| particle_type | `kega_boom` | компилируется |  |
| particle_type | `pig_cloud` | компилируется |  |
| particle_type | `poop` | компилируется |  |
| particle_type | `poop_bubble` | компилируется |  |
| particle_type | `poop_cloud` | компилируется |  |
| particle_type | `purgative_cloud` | компилируется |  |
| point_of_interest_type | `lenin_bust` | компилируется |  |
| potion | `bvsod_potion` | компилируется |  |
| potion | `egged_potion` | компилируется |  |
| potion | `empregnation_potion` | компилируется |  |
| potion | `meteorism_potion` | компилируется |  |
| potion | `poop_potion` | компилируется |  |
| potion | `poop_walking_potion` | компилируется |  |
| potion | `purgative_potion` | компилируется |  |
| potion | `purgenman_blessing_potion` | компилируется |  |
| potion | `rectal_thrust_potion` | компилируется |  |
| potion | `unlevitation_potion` | компилируется |  |
| recipe_serializer | `elephanting` | проверено в игре | GameTest `customRecipes`: рецепты загружаются, числа из JSON; `purgenFactoryRecipeNetworkCodec` — сетевой кодек фабрики |
| recipe_serializer | `purgen_catalyst` | проверено в игре | GameTest `customRecipes`: рецепты загружаются, числа из JSON; `purgenFactoryRecipeNetworkCodec` — сетевой кодек фабрики |
| recipe_serializer | `purgen_factory` | проверено в игре | GameTest `customRecipes`: рецепты загружаются, числа из JSON; `purgenFactoryRecipeNetworkCodec` — сетевой кодек фабрики |
| recipe_type_id | `elephanting` | проверено в игре | GameTest `customRecipes`: рецепты типа находятся по входу |
| recipe_type_id | `purgen_catalyst` | проверено в игре | GameTest `customRecipes`: рецепты типа находятся по входу |
| recipe_type_id | `purgen_factory` | проверено в игре | GameTest `customRecipes`: рецепты типа находятся по входу |
| sound_event | `alpha_bomb` | компилируется |  |
| sound_event | `beaver_spider_ambient` | компилируется |  |
| sound_event | `beaver_spider_chop` | компилируется |  |
| sound_event | `beaverzombie_ambient_1` | компилируется |  |
| sound_event | `beaverzombie_ambient_2` | компилируется |  |
| sound_event | `beaverzombie_ambient_3` | компилируется |  |
| sound_event | `beaverzombie_ambient_4` | компилируется |  |
| sound_event | `beaverzombie_ambient_5` | компилируется |  |
| sound_event | `blabbit_live_0` | компилируется |  |
| sound_event | `blabbit_live_1` | компилируется |  |
| sound_event | `blabbit_live_2` | компилируется |  |
| sound_event | `blabbit_live_3` | компилируется |  |
| sound_event | `clown_horn` | компилируется |  |
| sound_event | `factory_heater` | компилируется |  |
| sound_event | `fart` | компилируется |  |
| sound_event | `moss_elephant_angry_proot` | компилируется |  |
| sound_event | `moss_elephant_proot` | компилируется |  |
| sound_event | `whistle` | компилируется |  |
<!-- END:registry -->

### Mixins
<!-- BEGIN:mixins -->
| Mixin | Сторона | Статус | Примечание |
|---|---|---|---|
| `ShearsDispenserItemBehaviorMixin` | mixins | компилируется | tryShearBeehive: применился (сервер/клиент); поведение — TESTING.md §8 |
| `LivingEntityCanStandOnFluidMixin` | mixins | компилируется | canStandOnFluid HEAD: применился |
| `client.PlayerRendererMixin` | client | компилируется | getArmPose INVOKE_ASSIGN getItemInHand: применился |
| `client.LevelRendererMixin` | client | компилируется | renderSky(Matrix4f…) и renderSectionLayer: инъекции применились (defaultRequire 1), код неба выполнялся в runClientTest без ошибок; картинка глазами не проверена |
| `client.FogRendererMixin` | client | компилируется | setupColor/clearColor: применился; визуально не проверено |
<!-- END:mixins -->

### Access transformer
<!-- BEGIN:at -->
| Строка 1.20.1 | Статус | Что стало |
|---|---|---|
| `public net.minecraft.server.MinecraftServer f_129744_` | удалено (см. причину) | не используется кодом мода → убрано |
| `public net.minecraft.world.item.crafting.RecipeManager$byType` | удалено (см. причину) | неверная цель (byType — поле, а не класс), не используется → убрано |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity$BeeData` | удалено (см. причину) | не используется (у бюста свой BeeData) → убрано |
| `public-f net.minecraft.world.entity.Mob m_6096_(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;` | компилируется | оставлено: public-f Mob interact(...) (BlabbitEntity переопределяет final-метод) |
| `public net.minecraft.world.entity.Mob m_21499_(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;` | компилируется | оставлено: checkAndHandleImportantInteractions |
| `public net.minecraft.world.level.block.BeehiveBlock m_49603_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V` | компилируется | оставлено: trySpawnDripParticles |
| `public net.minecraft.world.level.block.BeehiveBlock m_49654_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z` | компилируется | оставлено: hiveContainsBees |
| `public net.minecraft.world.level.block.BeehiveBlock m_49649_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V` | компилируется | оставлено: angerNearbyBees |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity m_155161_(Lnet/minecraft/nbt/CompoundTag;)V` | удалено (см. причину) | removeIgnoredBeeTags удалён в 1.20.5 → своя копия в LeninBustBlockEntity, строка убрана |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity m_58736_(ILnet/minecraft/world/entity/animal/Bee;)V` | удалено (см. причину) | setBeeReleaseData ушёл в Occupant (private) → своя копия, строка убрана |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity m_58759_(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BeehiveBlockEntity$BeeReleaseStatus;)Ljava/util/List;` | компилируется | оставлено: releaseAllOccupants |
| `public net.minecraft.world.entity.LivingEntity m_262803_()Lnet/minecraft/world/phys/Vec3;` | удалено (см. причину) | getMeleeAttackReferencePosition удалён в 1.20.2 → LegacyMeleeAttackGoal, строка убрана |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity f_58732_` | удалено (см. причину) | stored уже public в NeoForge и не используется → убрано |
| `public net.minecraft.world.level.block.entity.BeehiveBlockEntity f_58733_` | удалено (см. причину) | savedFlowerPos уже public в NeoForge и не используется → убрано |
| `public-f net.minecraft.client.renderer.LevelRenderer f_109458_` | удалено (см. причину) | hasRenderedAllChunks нет в 1.21.1, не используется → убрано |
<!-- END:at -->

### Ресурсы
<!-- BEGIN:resources -->
| Папка 1.20.1 | Файлов | Статус | Примечание |
|---|---|---|---|
| `.` | 2 | компилируется |  |
| `META-INF` | 2 | компилируется |  |
| `assets/jigsaw_pp` | 1 | компилируется |  |
| `assets/jigsaw_pp/blockstates` | 38 | компилируется |  |
| `assets/jigsaw_pp/lang` | 2 | компилируется |  |
| `assets/jigsaw_pp/models/block` | 55 | компилируется |  |
| `assets/jigsaw_pp/models/item` | 211 | компилируется |  |
| `assets/jigsaw_pp/particles` | 8 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/categories` | 8 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/entries/fauna` | 6 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/entries/flora` | 1 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/entries/poop_basics` | 1 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/en_us/entries/purgen` | 7 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/categories` | 8 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/entries/fauna` | 6 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/entries/flora` | 1 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/entries/poop_basics` | 1 | компилируется |  |
| `assets/jigsaw_pp/patchouli_books/kapital/ru_ru/entries/purgen` | 7 | компилируется |  |
| `assets/jigsaw_pp/sounds` | 20 | компилируется |  |
| `assets/jigsaw_pp/textures/block` | 85 | компилируется |  |
| `assets/jigsaw_pp/textures/block/shit` | 1 | компилируется |  |
| `assets/jigsaw_pp/textures/entity` | 19 | компилируется |  |
| `assets/jigsaw_pp/textures/environment` | 1 | компилируется |  |
| `assets/jigsaw_pp/textures/gui` | 7 | компилируется |  |
| `assets/jigsaw_pp/textures/item` | 157 | компилируется |  |
| `assets/jigsaw_pp/textures/mob_effect` | 13 | компилируется |  |
| `assets/jigsaw_pp/textures/models/armor` | 25 | компилируется |  |
| `assets/jigsaw_pp/textures/painting` | 12 | компилируется |  |
| `assets/jigsaw_pp/textures/particle` | 17 | компилируется |  |
| `data/forge/tags/items` | 5 | компилируется |  |
| `data/forge/tags/items/crops` | 1 | компилируется |  |
| `data/forge/tags/items/vegetables` | 1 | компилируется |  |
| `data/jigsaw_pp/attack_animations` | 3 | компилируется |  |
| `data/jigsaw_pp/forge/biome_modifier` | 6 | компилируется |  |
| `data/jigsaw_pp/loot_tables/blocks` | 5 | компилируется |  |
| `data/jigsaw_pp/loot_tables/entities` | 3 | компилируется |  |
| `data/jigsaw_pp/patchouli_books/kapital` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/blasting` | 4 | компилируется |  |
| `data/jigsaw_pp/recipes/compat` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/compacting` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/crushing` | 3 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/cutting` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/deploying` | 3 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/draining` | 2 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/filling` | 3 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/item_application` | 2 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/milling` | 2 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/mixing` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/create/pressing` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/everythingisedibleeie` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/railways_liquid_fuel` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/tconstruct` | 4 | компилируется |  |
| `data/jigsaw_pp/recipes/compat/thermal` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/crafting` | 97 | компилируется |  |
| `data/jigsaw_pp/recipes/crafting/beaweed` | 8 | компилируется |  |
| `data/jigsaw_pp/recipes/crafting/grenades` | 6 | компилируется |  |
| `data/jigsaw_pp/recipes/crafting/legacy_armor` | 12 | компилируется |  |
| `data/jigsaw_pp/recipes/crafting/materials` | 7 | компилируется |  |
| `data/jigsaw_pp/recipes/crafting/purgen_ammunition` | 6 | компилируется |  |
| `data/jigsaw_pp/recipes/elephanting` | 5 | компилируется |  |
| `data/jigsaw_pp/recipes/purgen_catalyst` | 13 | компилируется |  |
| `data/jigsaw_pp/recipes/purgen_factory/lava` | 5 | компилируется |  |
| `data/jigsaw_pp/recipes/purgen_factory/milk` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/purgen_factory/poop` | 2 | компилируется |  |
| `data/jigsaw_pp/recipes/purgen_factory/water` | 4 | компилируется |  |
| `data/jigsaw_pp/recipes/smelting` | 1 | компилируется |  |
| `data/jigsaw_pp/recipes/smoking` | 3 | компилируется |  |
| `data/jigsaw_pp/recipes/stonecutting` | 1 | компилируется |  |
| `data/jigsaw_pp/tags/items` | 8 | компилируется |  |
| `data/jigsaw_pp/weapon_attributes` | 30 | компилируется |  |
| `data/jigsaw_pp/worldgen/configured_feature` | 1 | компилируется |  |
| `data/jigsaw_pp/worldgen/placed_feature` | 1 | компилируется |  |
| `data/minecraft/tags/blocks` | 4 | компилируется |  |
| `data/minecraft/tags/blocks/mineable` | 3 | компилируется |  |
| `data/minecraft/tags/painting_variant` | 1 | компилируется |  |
| `data/minecraft/tags/point_of_interest_type` | 1 | компилируется |  |
<!-- END:resources -->

### Java-файлы
<!-- BEGIN:java -->
Всего файлов в эталоне: 433

| Файл | Статус | Примечание |
|---|---|---|
| `JigsawPpMod.java` | проверено в игре | запуск сервера, клиента и GameTest-сервера |
| `block/BeaverComputerBlock.java` | компилируется |  |
| `block/BeaweedBlock.java` | компилируется |  |
| `block/BlabeggBlock.java` | компилируется |  |
| `block/BottleOPricelBlock.java` | компилируется |  |
| `block/ChocolateBlock.java` | компилируется |  |
| `block/CoalFossilBlock.java` | компилируется |  |
| `block/CoproliteBlock.java` | компилируется |  |
| `block/CreativeHeatSourceBlock.java` | компилируется |  |
| `block/DiamondIronBlock.java` | компилируется |  |
| `block/FatBlock.java` | компилируется |  |
| `block/MoldBlock.java` | компилируется |  |
| `block/PWHatBlock.java` | компилируется |  |
| `block/PigTuffyak.java` | компилируется |  |
| `block/PlateBreadBlock.java` | компилируется |  |
| `block/PlateEmptyBlock.java` | компилируется |  |
| `block/PoonamiBlock.java` | компилируется |  |
| `block/PorkBlock.java` | компилируется |  |
| `block/PsychoStoneBlock.java` | компилируется |  |
| `block/RandompotBlock.java` | компилируется |  |
| `block/ShitBlock.java` | компилируется |  |
| `block/ThronBlock.java` | компилируется |  |
| `block/crops/Beaweed.java` | компилируется |  |
| `block/drist_tnt/DristTntBlock.java` | компилируется |  |
| `block/drist_tnt/DristTntItemExtension.java` | компилируется |  |
| `block/drist_tnt/IPoopExplosive.java` | компилируется |  |
| `block/drist_tnt/PooclearTntBlock.java` | компилируется |  |
| `block/drist_tnt/PooclearTntItemExtension.java` | компилируется |  |
| `block/entity/FactoryHeaterBlockEntity.java` | компилируется |  |
| `block/entity/LeninBustBlockEntity.java` | проверено в игре | GameTest `leninBustKeepsBees` |
| `block/entity/PurgenFactoryBlockEntity.java` | проверено в игре | GameTest `purgenFactoryCycle` (без катализатора в слоте 4) |
| `block/entity/init/ModBlockEntities.java` | проверено в игре | регистрация и capabilities; GameTest `purgenFactoryCycle` |
| `block/factory_heater/FactoryHeatProducer.java` | компилируется |  |
| `block/factory_heater/FactoryHeaterBlock.java` | компилируется |  |
| `block/init/ItemBlockRenders.java` | компилируется |  |
| `block/init/ModBlocks.java` | проверено в игре | регистрация при каждом запуске; GameTest `blocksPlaceAndBreak` |
| `block/kega/Goon.java` | компилируется |  |
| `block/kega/KegaBlock.java` | компилируется |  |
| `block/kega/KegaNullBlock.java` | компилируется |  |
| `block/lenin_bust/LeninBustBlock.java` | проверено в игре | GameTest `blocksPlaceAndBreak` (было падение регистрации из-за своего `honey_level` — исправлено) |
| `block/purgen_factory/PurgenCatalystRecipeReader.java` | компилируется | вызывается фабрикой только при катализаторе в слоте 4; ни один запуск этого не делал |
| `block/purgen_factory/PurgenFactoryBlock.java` | компилируется |  |
| `block/purgen_factory/PurgenPiluleBuilder.java` | проверено в игре | GameTest `purgenFactoryCycle`: собирает пилюлю |
| `block/teapot/BlackTeapotBlock.java` | компилируется |  |
| `block/teapot/FarFuhrerBlock.java` | компилируется |  |
| `block/teapot/RawTeapotBlock.java` | компилируется |  |
| `block/teapot/TeapotBlock.java` | компилируется |  |
| `block/tntpot/NuclearTeapotBlock.java` | компилируется |  |
| `block/tntpot/NuclearTeapotItemExtension.java` | компилируется |  |
| `block/tntpot/TntPotBlock.java` | компилируется |  |
| `block/tntpot/TntPotItemExtension.java` | компилируется |  |
| `block/yoba/YobaBlock.java` | компилируется |  |
| `block/yoba/YobaDispenserExtension.java` | компилируется |  |
| `block/yoba/YobaPoopBlock.java` | компилируется |  |
| `client/gui/BeaverSODOverlay.java` | компилируется |  |
| `client/gui/PoopOverlay.java` | компилируется |  |
| `client/screen/FluidTankRenderer.java` | компилируется |  |
| `client/screen/ModMenuTypes.java` | компилируется |  |
| `client/screen/purgen_factory/PurgenFactoryMenu.java` | компилируется |  |
| `client/screen/purgen_factory/PurgenFactoryScreen.java` | компилируется |  |
| `compat/ElephantingCategory.java` | компилируется |  |
| `compat/JEIJigsawPpModPlugin.java` | компилируется |  |
| `compat/PurgenCatalystCategory.java` | компилируется |  |
| `compat/PurgenFactoryCategory.java` | компилируется |  |
| `config/ModServerConfigs.java` | компилируется |  |
| `datagen/loot/ModBlocksLootTables.java` | компилируется |  |
| `effect/BeaverSODeffect.java` | компилируется |  |
| `effect/EggedEffect.java` | компилируется |  |
| `effect/EmpregnationEffect.java` | компилируется |  |
| `effect/MeteorismEffect.java` | компилируется |  |
| `effect/PoopEffect.java` | компилируется |  |
| `effect/PoopWalkingEffect.java` | компилируется |  |
| `effect/PurgativeEffect.java` | компилируется |  |
| `effect/PurgenManBlessingEffect.java` | компилируется |  |
| `effect/RadiationEffect.java` | компилируется |  |
| `effect/RandomBadEffect.java` | компилируется |  |
| `effect/RandomGoodEffect.java` | компилируется |  |
| `effect/RectalThrustEffect.java` | компилируется |  |
| `effect/UnlevitationEffect.java` | компилируется |  |
| `effect/init/ModEffects.java` | проверено в игре | регистрация при каждом запуске; GameTest `effectsApplyAndTick` |
| `enchantment/ModEnchantments.java` | компилируется |  |
| `enchantment/PurgenArmorPiercing.java` | компилируется |  |
| `entity/armor/BellyJunkModel.java` | компилируется |  |
| `entity/armor/BellyModel.java` | компилируется |  |
| `entity/armor/ChickMaskModel.java` | компилируется |  |
| `entity/armor/ClownNoseModel.java` | компилируется |  |
| `entity/armor/DoctorHelmetModel.java` | компилируется |  |
| `entity/armor/GasMaskModel.java` | компилируется |  |
| `entity/armor/HitlerNoseModel.java` | компилируется |  |
| `entity/armor/JokerNoseModel.java` | компилируется |  |
| `entity/armor/JotaroHatModel.java` | компилируется |  |
| `entity/armor/JunkModel.java` | компилируется |  |
| `entity/armor/MerchantMaskModel.java` | компилируется |  |
| `entity/armor/OnionModel.java` | компилируется |  |
| `entity/armor/SuicideVestModel.java` | компилируется |  |
| `entity/armor/TeethModel.java` | компилируется |  |
| `entity/armor/beaver/BeaverBodyModel.java` | компилируется |  |
| `entity/armor/beaver/BeaverBootsModel.java` | компилируется |  |
| `entity/armor/beaver/BeaverHatModel.java` | компилируется |  |
| `entity/beaverSpider/BeaverSpiderAttackGoal.java` | компилируется |  |
| `entity/beaverSpider/BeaverSpiderEntity.java` | компилируется |  |
| `entity/beaverSpider/BeaverSpiderModel.java` | компилируется |  |
| `entity/beaverSpider/BeaverSpiderNearestAttackableTarget.java` | компилируется |  |
| `entity/beaverSpider/BeaverSpiderRenderer.java` | компилируется |  |
| `entity/beaver_zombie/AbstractBeaverZombieModel.java` | компилируется |  |
| `entity/beaver_zombie/AbstractBeaverZombieRenderer.java` | компилируется |  |
| `entity/beaver_zombie/BeaverZombieAttackGoal.java` | компилируется |  |
| `entity/beaver_zombie/BeaverZombieEatTreeGoal.java` | компилируется |  |
| `entity/beaver_zombie/BeaverZombieEntity.java` | проверено в игре | GameTest `entitiesLiveAndSave` (было падение синхронизируемых данных — исправлено) |
| `entity/beaver_zombie/BeaverZombieGoToWoodGoal.java` | компилируется |  |
| `entity/beaver_zombie/BeaverZombieModel.java` | компилируется |  |
| `entity/beaver_zombie/BeaverZombieRenderer.java` | компилируется |  |
| `entity/beaver_zombie/beaver_zombie_spawner/BeaverZombieSpawner.java` | компилируется |  |
| `entity/beaver_zombie/beaver_zombie_spawner/BeaverZombieSpawnerModel.java` | компилируется |  |
| `entity/beaver_zombie/beaver_zombie_spawner/BeaverZombieSpawnerRenderer.java` | компилируется |  |
| `entity/beaver_zombie/beaver_zombie_spawner/SpawnBeaverZombieGoal.java` | компилируется |  |
| `entity/blabbit/BlabbitAnimationDefinitions.java` | компилируется |  |
| `entity/blabbit/BlabbitEntity.java` | компилируется |  |
| `entity/blabbit/BlabbitGoals.java` | компилируется |  |
| `entity/blabbit/BlabbitModel.java` | компилируется |  |
| `entity/blabbit/BlabbitRenderer.java` | компилируется |  |
| `entity/cursed_cow/CowTransformationHandler.java` | компилируется |  |
| `entity/cursed_cow/CursedCowEntity.java` | компилируется |  |
| `entity/cursed_cow/CursedCowRenderer.java` | компилируется |  |
| `entity/drist_tnt/DristTntRenderer.java` | компилируется |  |
| `entity/drist_tnt/PooclearTnt.java` | компилируется |  |
| `entity/drist_tnt/PooclearTntRenderer.java` | компилируется |  |
| `entity/drist_tnt/PrimedDristTnt.java` | компилируется |  |
| `entity/emitters/AbstractEmitterEntity.java` | компилируется |  |
| `entity/emitters/BrownHoleGasEmitterEntity.java` | компилируется |  |
| `entity/emitters/EmitterProjectile.java` | компилируется |  |
| `entity/emitters/EmitterUtils.java` | компилируется |  |
| `entity/emitters/FartGasEmitterEntity.java` | компилируется |  |
| `entity/emitters/GasEmitterEntity.java` | компилируется |  |
| `entity/emitters/PoopGasEmitterEntity.java` | компилируется |  |
| `entity/emitters/PurgativeGasEmitterEntity.java` | компилируется |  |
| `entity/emitters/SmokeGasEmitterEntity.java` | компилируется |  |
| `entity/gentleman/GentleManEntity.java` | компилируется |  |
| `entity/gentleman/GentleManGoals.java` | компилируется |  |
| `entity/gentleman/GentleManWatchingEntity.java` | компилируется |  |
| `entity/gentleman/model/AbstractGentleManModel.java` | компилируется |  |
| `entity/gentleman/model/AbstractGentleManRenderer.java` | компилируется |  |
| `entity/gentleman/model/AbstractGentleManWatchingRenderer.java` | компилируется |  |
| `entity/gentleman/model/GentleManRenderer.java` | компилируется |  |
| `entity/gentleman/model/GentleManWatchingRenderer.java` | компилируется |  |
| `entity/gentleman/model/GentlemanModel.java` | компилируется |  |
| `entity/init/EntityRenders.java` | компилируется |  |
| `entity/init/ModEntities.java` | проверено в игре | регистрация при каждом запуске; GameTest `entitiesLiveAndSave` |
| `entity/init/ModModelLayers.java` | компилируется |  |
| `entity/jetstream_chair/JetstreamChairEntity.java` | компилируется |  |
| `entity/jetstream_chair/JetstreamChairItem.java` | компилируется |  |
| `entity/jetstream_chair/JetstreamChairModel.java` | компилируется |  |
| `entity/jetstream_chair/JetstreamChairRenderer.java` | компилируется |  |
| `entity/moss_elephant/MossElephantAnimationDefinitions.java` | компилируется |  |
| `entity/moss_elephant/MossElephantEntity.java` | компилируется |  |
| `entity/moss_elephant/MossElephantModel.java` | компилируется |  |
| `entity/moss_elephant/MossElephantRenderer.java` | компилируется |  |
| `entity/plunger/PlungerModel.java` | компилируется |  |
| `entity/plunger/ThrownPlungerEntity.java` | компилируется |  |
| `entity/plunger/ThrownPlungerRenderer.java` | компилируется |  |
| `entity/projectile/BeaverBombProjectile.java` | компилируется |  |
| `entity/projectile/BeaverzookaEntity.java` | компилируется |  |
| `entity/projectile/DristTntStickProjectile.java` | компилируется |  |
| `entity/projectile/ExtinguisherProjectile.java` | компилируется |  |
| `entity/projectile/NuclearTeapotMissileEntity.java` | компилируется |  |
| `entity/projectile/PoopisEntity.java` | компилируется |  |
| `entity/projectile/PoopsEntity.java` | компилируется |  |
| `entity/projectile/PurgenPiluleProjectile.java` | компилируется |  |
| `entity/projectile/SlonProjectile.java` | компилируется |  |
| `entity/projectile/TeapotMissileEntity.java` | компилируется |  |
| `entity/projectile/ThrownSweetBreadProjectile.java` | компилируется |  |
| `entity/projectile/TreeProjectile.java` | компилируется |  |
| `entity/projectile/floppa_missile/FloppaMissileEntity.java` | компилируется |  |
| `entity/projectile/floppa_missile/FloppaMissileModel.java` | компилируется |  |
| `entity/projectile/floppa_missile/FloppaMissileRenderer.java` | компилируется |  |
| `entity/projectile/floppa_missile/SlonGunGreenProjectile.java` | компилируется |  |
| `entity/projectile/granadeProjectiles/AbstractGrenadeProjectile.java` | компилируется |  |
| `entity/projectile/granadeProjectiles/GassyGrenadeProjectile.java` | компилируется |  |
| `entity/projectile/granadeProjectiles/PonosGrenadeProjectile.java` | компилируется |  |
| `entity/projectile/granadeProjectiles/PurgenGrenadeProjectile.java` | компилируется |  |
| `entity/projectile/granadeProjectiles/SmokeGrenadeProjectile.java` | компилируется |  |
| `entity/rocket/RocketEntity.java` | компилируется |  |
| `entity/rocket/RocketItem.java` | компилируется |  |
| `entity/rocket/RocketModel.java` | компилируется |  |
| `entity/rocket/RocketRenderer.java` | компилируется |  |
| `entity/stone_beaver/StoneBeaverEntity.java` | компилируется |  |
| `entity/stone_beaver/StoneBeaverGoals.java` | компилируется |  |
| `entity/stone_beaver/StoneBeaverModel.java` | компилируется |  |
| `entity/stone_beaver/StoneBeaverRenderer.java` | компилируется |  |
| `entity/teapod/blackTeapodSpider/BlackTeapodSpider.java` | компилируется |  |
| `entity/teapod/blackTeapodSpider/BlackTeapodSpiderRender.java` | компилируется |  |
| `entity/teapod/rawTeapodSpider/RawTeapodSpider.java` | компилируется |  |
| `entity/teapod/rawTeapodSpider/RawTeapodSpiderRender.java` | компилируется |  |
| `entity/teapod/teapodSpider/TeapodAtackGoal.java` | компилируется |  |
| `entity/teapod/teapodSpider/TeapodSpider.java` | проверено в игре | GameTest `entitiesLiveAndSave` (было падение синхронизируемых данных — исправлено) |
| `entity/teapod/teapodSpider/TeapodSpiderGoals.java` | компилируется |  |
| `entity/teapod/teapodSpider/TeapodSpiderModel.java` | компилируется |  |
| `entity/teapod/teapodSpider/TeapodSpiderRender.java` | компилируется |  |
| `entity/tntpot/NuclearTeapotRenderer.java` | компилируется |  |
| `entity/tntpot/PrimedNuclearTeapot.java` | компилируется |  |
| `entity/tntpot/PrimedTntPot.java` | компилируется |  |
| `entity/tntpot/TntPotRenderer.java` | компилируется |  |
| `event/DamagedWithVestEvent.java` | компилируется |  |
| `event/DiedWithEmpregnationEvent.java` | компилируется |  |
| `event/DiedWithPurgativeEvent.java` | компилируется |  |
| `event/DiedWithVestEvent.java` | компилируется |  |
| `event/EntityHurtWithBeaverKnife.java` | компилируется |  |
| `event/OnBottleUseEvent.java` | компилируется |  |
| `event/PatchouliGiving.java` | компилируется |  |
| `event/PigkaxeRecipe.java` | компилируется |  |
| `event/PonosFluidInteractionHandler.java` | компилируется |  |
| `event/TotemOfShitEvent.java` | компилируется |  |
| `event/VestBreakEvent.java` | компилируется |  |
| `event/apoocalypse/LivingEntityTickUpdate.java` | компилируется |  |
| `event/init/ClientEvents.java` | компилируется |  |
| `event/init/ModEventBusClientEvents.java` | компилируется |  |
| `event/init/ModEventBusEvents.java` | компилируется |  |
| `event/init/ModEvents.java` | компилируется |  |
| `fluid/fat/FatBucketItemExtension.java` | компилируется |  |
| `fluid/fat/FatFluid.java` | компилируется |  |
| `fluid/fat/FatFluidBlock.java` | компилируется |  |
| `fluid/fat/FatFluidType.java` | компилируется |  |
| `fluid/init/ModFluidTypes.java` | компилируется |  |
| `fluid/init/ModFluids.java` | компилируется |  |
| `fluid/ponos/PonosBucketItemExtension.java` | компилируется |  |
| `fluid/ponos/PonosFluid.java` | компилируется |  |
| `fluid/ponos/PonosFluidBlock.java` | компилируется |  |
| `fluid/ponos/PonosFluidType.java` | компилируется |  |
| `gamerules/ModGameRules.java` | компилируется |  |
| `gas/AbstractGasClass.java` | компилируется |  |
| `gas/BrownHoleGasClass.java` | компилируется |  |
| `gas/EffectGasClass.java` | компилируется |  |
| `gas/FartGasClass.java` | компилируется |  |
| `gas/PoopGasClass.java` | компилируется |  |
| `gas/PurgativeGasClass.java` | компилируется |  |
| `gas/SmokeGasClass.java` | компилируется |  |
| `init/ModDatas.java` | компилируется |  |
| `init/ModGamerules.java` | компилируется |  |
| `init/ModKeyBinds.java` | компилируется |  |
| `init/ModPaintings.java` | компилируется |  |
| `init/ModSounds.java` | компилируется |  |
| `init/ModTabs.java` | компилируется |  |
| `init/ModTags.java` | компилируется |  |
| `item/AdminStickItem.java` | компилируется |  |
| `item/BatchSizeCardItem.java` | компилируется |  |
| `item/BeaverAxeItem.java` | компилируется |  |
| `item/BeaverKnifeItem.java` | компилируется |  |
| `item/BeaverzookaItem.java` | компилируется |  |
| `item/BeaweedDustItem.java` | компилируется |  |
| `item/BeaweedNutItem.java` | компилируется |  |
| `item/BeaweedScumItem.java` | компилируется |  |
| `item/BeaweedSoupItem.java` | компилируется |  |
| `item/BlabballItem.java` | компилируется |  |
| `item/DellistItem.java` | компилируется |  |
| `item/DetonatorItem.java` | компилируется |  |
| `item/DiamondIronIngotItem.java` | компилируется |  |
| `item/DristButtonItem.java` | компилируется |  |
| `item/EggsItem.java` | компилируется |  |
| `item/ElephantPickaxeItem.java` | компилируется |  |
| `item/FartGunItem.java` | компилируется |  |
| `item/ForkItem.java` | компилируется |  |
| `item/FriedBeaweedSeedsItem.java` | компилируется |  |
| `item/FriedSoupItem.java` | компилируется |  |
| `item/GruelItem.java` | компилируется |  |
| `item/HalfHeartOfTheSeaItem.java` | компилируется |  |
| `item/HotFatItem.java` | компилируется |  |
| `item/MarmosetItem.java` | компилируется |  |
| `item/MoldItem.java` | компилируется |  |
| `item/MossElephantPickaxeItem.java` | компилируется |  |
| `item/MossElephantThumbItem.java` | компилируется |  |
| `item/NutcrackerItem.java` | компилируется |  |
| `item/PigkaxeItem.java` | компилируется |  |
| `item/PomatoItem.java` | компилируется |  |
| `item/PooPickaxeItem.java` | компилируется |  |
| `item/PoopedBreadItem.java` | компилируется |  |
| `item/PurgenBundleItem.java` | компилируется |  |
| `item/RadioHatItem.java` | компилируется |  |
| `item/SapperShovelItem.java` | компилируется |  |
| `item/SawdustSoupItem.java` | компилируется |  |
| `item/StrawberryElephantPickaxeItem.java` | компилируется |  |
| `item/TallowItem.java` | компилируется |  |
| `item/TeapotCannonItem.java` | компилируется |  |
| `item/TeapotDrillItem.java` | компилируется |  |
| `item/TeapotHammerItem.java` | компилируется |  |
| `item/TeapotLauncherItem.java` | компилируется |  |
| `item/TeapotRiffleItem.java` | компилируется |  |
| `item/TotemOfShitItem.java` | компилируется |  |
| `item/TreeLauncherItem.java` | компилируется |  |
| `item/Tube19Item.java` | компилируется |  |
| `item/UselessPieItem.java` | компилируется |  |
| `item/armor/AlcoshirtItem.java` | компилируется |  |
| `item/armor/BeaverItem.java` | компилируется |  |
| `item/armor/BellyItem.java` | компилируется |  |
| `item/armor/BellyJunkItem.java` | компилируется |  |
| `item/armor/ChickMaskItem.java` | компилируется |  |
| `item/armor/ClownNoseItem.java` | компилируется |  |
| `item/armor/DoctorHelmetItem.java` | компилируется |  |
| `item/armor/ExpectoratorItem.java` | компилируется |  |
| `item/armor/GasMaskItem.java` | компилируется |  |
| `item/armor/HazmatItem.java` | компилируется |  |
| `item/armor/HitlerNoseItem.java` | компилируется |  |
| `item/armor/JokerNoseItem.java` | компилируется |  |
| `item/armor/JotaroHatItem.java` | компилируется |  |
| `item/armor/JunkItem.java` | компилируется |  |
| `item/armor/MerchantMaskItem.java` | компилируется |  |
| `item/armor/MilitaryBootsItem.java` | компилируется |  |
| `item/armor/OnionItem.java` | компилируется |  |
| `item/armor/PudgeApronItem.java` | компилируется |  |
| `item/armor/SlaveItem.java` | компилируется |  |
| `item/armor/StrapsItem.java` | компилируется |  |
| `item/armor/SuicideVestItem.java` | компилируется |  |
| `item/armor/TeethItem.java` | компилируется |  |
| `item/armor/UnderwearItem.java` | компилируется |  |
| `item/beaver_bomb/BeaverBombItem.java` | компилируется |  |
| `item/beaver_bomb/BeaverBombItemExtension.java` | компилируется |  |
| `item/drist_tnt_stick/DristTntStickItem.java` | компилируется |  |
| `item/drist_tnt_stick/DristTntStickItemExtension.java` | компилируется |  |
| `item/extinguisher/ExtinguisherItem.java` | компилируется |  |
| `item/extinguisher/ExtinguisherItemExtension.java` | компилируется |  |
| `item/gas_bottle/AbstractGasBottleItem.java` | компилируется |  |
| `item/gas_bottle/GasBottleDispenserExtension.java` | компилируется |  |
| `item/grenades/AbstractGrenadeItem.java` | компилируется |  |
| `item/grenades/GassyGrenadeItem.java` | компилируется |  |
| `item/grenades/GrenadeItemExtension.java` | компилируется |  |
| `item/grenades/GrenadeLauncherItem.java` | компилируется |  |
| `item/grenades/PonosGrenadeItem.java` | компилируется |  |
| `item/grenades/PurgenGrenadeItem.java` | компилируется |  |
| `item/grenades/SmokeGrenadeItem.java` | компилируется |  |
| `item/init/ModCompostableItems.java` | компилируется |  |
| `item/init/ModFuels.java` | компилируется |  |
| `item/init/ModItemProperties.java` | компилируется |  |
| `item/init/ModItems.java` | проверено в игре | регистрация при каждом запуске; GameTest `itemsSaveAndLoad` |
| `item/materials/FittingItem.java` | компилируется |  |
| `item/materials/RadiationCatalystActivatedItem.java` | компилируется |  |
| `item/materials/RadiationCatalystNonActivatedItem.java` | компилируется |  |
| `item/pilule/AbstractPiluleItem.java` | проверено в игре | GameTest `piluleEffects`, `piluleStacking` |
| `item/pilule/AdvancedPurgenPiluleItem.java` | компилируется |  |
| `item/pilule/BasicPurgenPiluleItem.java` | компилируется |  |
| `item/pilule/CrystalPurgenPiluleItem.java` | компилируется |  |
| `item/pilule/EmptyPiluleItem.java` | компилируется |  |
| `item/pilule/NuclearPurgenPiluleItem.java` | компилируется |  |
| `item/pilule/PiluleItemExtension.java` | компилируется |  |
| `item/plunger/PlungerItem.java` | компилируется |  |
| `item/poops/PoopisItem.java` | компилируется |  |
| `item/poops/PoopisItemExtension.java` | компилируется |  |
| `item/poops/PoopsItem.java` | компилируется |  |
| `item/poops/PoopsItemExtension.java` | компилируется |  |
| `item/pspack/ArmItem.java` | компилируется |  |
| `item/pspack/BeaverStaffHoneyItem.java` | проверено в игре | GameTest `beaverStaffVictim` (только ПКМ; удар с отбрасыванием не проверялся) |
| `item/pspack/BeaverStaffItem.java` | проверено в игре | GameTest `beaverStaffVictim` |
| `item/pspack/BeaweedCheckerItem.java` | компилируется |  |
| `item/pspack/BrownCutlassItem.java` | компилируется |  |
| `item/pspack/CrossItem.java` | компилируется |  |
| `item/pspack/EmptyBottleItem.java` | компилируется |  |
| `item/pspack/ErshikItem.java` | компилируется |  |
| `item/pspack/FriendshipFanItem.java` | компилируется |  |
| `item/pspack/LadleItem.java` | компилируется |  |
| `item/pspack/PaddleItem.java` | компилируется |  |
| `item/pspack/PirateCutlassItem.java` | компилируется |  |
| `item/pspack/PizdoorItem.java` | компилируется |  |
| `item/pspack/PonosCutlassItem.java` | компилируется |  |
| `item/pspack/PricelRapierItem.java` | компилируется |  |
| `item/pspack/RoadSignItem.java` | компилируется |  |
| `item/pspack/RoseBottleItem.java` | компилируется |  |
| `item/pspack/ShishkinItem.java` | компилируется |  |
| `item/pspack/ShitStickItem.java` | компилируется |  |
| `item/pspack/SkewerItem.java` | компилируется |  |
| `item/purgen_gun/PurgenGunItem.java` | компилируется |  |
| `item/purgen_gun/PurgenMachineGunItem.java` | компилируется |  |
| `item/purgen_recipe_helpers/AbstractPurgenRecipeHelperItem.java` | компилируется |  |
| `item/purgen_recipe_helpers/FloatToPercentsHelper.java` | компилируется |  |
| `item/shit_cup/ShitCupItem.java` | компилируется |  |
| `item/shit_cup/ShitCupItemExtension.java` | компилируется |  |
| `item/slon_gun/SlonGunCostilItem.java` | компилируется |  |
| `item/slon_gun/SlonGunGreenItem.java` | компилируется |  |
| `item/slon_gun/SlonGunItem.java` | компилируется |  |
| `item/sweet_bread/SweetBreadItem.java` | компилируется |  |
| `item/sweet_bread/SweetBreadItemExtension.java` | компилируется |  |
| `item/ut/CustomArmPoseItem.java` | компилируется |  |
| `item/ut/RadiationItem.java` | компилируется |  |
| `mixin/LivingEntityCanStandOnFluidMixin.java` | компилируется |  |
| `mixin/ShearsDispenserItemBehaviorMixin.java` | компилируется |  |
| `mixin/client/FogRendererMixin.java` | компилируется |  |
| `mixin/client/LevelRendererMixin.java` | компилируется |  |
| `mixin/client/PlayerRendererMixin.java` | компилируется |  |
| `networking/ModMessages.java` | компилируется |  |
| `networking/packet/FluidSyncS2CPacket.java` | компилируется |  |
| `networking/packet/SyncRocketDataPacket.java` | компилируется |  |
| `particles/FartCloudParticle.java` | компилируется |  |
| `particles/FlyParticle.java` | компилируется |  |
| `particles/KegaBoomParticle.java` | компилируется |  |
| `particles/ModParticleTypes.java` | компилируется |  |
| `particles/ModParticles.java` | компилируется |  |
| `particles/PigCloudParticle.java` | компилируется |  |
| `particles/PoopBubbleParticle.java` | компилируется |  |
| `particles/PoopCloudParticle.java` | компилируется |  |
| `particles/PoopParticle.java` | компилируется |  |
| `particles/PurgativeCloudParticle.java` | компилируется |  |
| `poi_types/ModPoiType.java` | компилируется |  |
| `poi_types/ModPoiTypes.java` | компилируется |  |
| `potion/ModPotions.java` | компилируется |  |
| `procedures/ExtinguisherProjectileParticle.java` | компилируется |  |
| `procedures/ExtinguisherUse.java` | компилируется |  |
| `procedures/FloppaMissileEntityFallsProcedure.java` | компилируется |  |
| `procedures/FloppaWashbowlRightclickedProcedure.java` | компилируется |  |
| `procedures/Honk.java` | компилируется |  |
| `procedures/Pair.java` | компилируется |  |
| `procedures/radio/IRadioActivatable.java` | компилируется |  |
| `procedures/radio/RadioUtils.java` | компилируется |  |
| `procedures/ut/Carbonise.java` | компилируется |  |
| `procedures/ut/DristExplosion.java` | компилируется |  |
| `procedures/ut/FireClear.java` | компилируется |  |
| `procedures/ut/GrenadeFinder.java` | компилируется |  |
| `procedures/ut/IPoopProtective.java` | компилируется |  |
| `procedures/ut/IsBiomeHotProcedure.java` | компилируется |  |
| `procedures/ut/IsInPoopOrPoopRain.java` | компилируется |  |
| `procedures/ut/Mossify.java` | компилируется |  |
| `procedures/ut/MouseUtil.java` | компилируется |  |
| `procedures/ut/NuclearShroom.java` | компилируется |  |
| `procedures/ut/PiluleStyles.java` | компилируется |  |
| `procedures/ut/PonosClear.java` | компилируется |  |
| `procedures/ut/PoopProtectionArmorConditions.java` | компилируется |  |
| `procedures/ut/PurgenApocalypseUtils.java` | компилируется |  |
| `procedures/ut/PurgenPiluleFinder.java` | компилируется |  |
| `procedures/ut/RegistriesGoon.java` | компилируется |  |
| `procedures/ut/TeapotExplosion.java` | компилируется |  |
| `procedures/ut/TreeSaplingFinder.java` | компилируется |  |
| `procedures/ut/Washing.java` | компилируется |  |
| `recipe/ElephantingRecipe.java` | проверено в игре | GameTest `customRecipes` |
| `recipe/ModRecipes.java` | компилируется |  |
| `recipe/ParsePotion.java` | проверено в игре | GameTest `customRecipes`: эффекты катализатора blaze_powder |
| `recipe/PurgenCatalystRecipe.java` | проверено в игре | GameTest `customRecipes`: числа blaze_powder |
| `recipe/PurgenFactoryRecipe.java` | проверено в игре | GameTest `customRecipes`, `purgenFactoryCycle`, `purgenFactoryRecipeNetworkCodec` |
<!-- END:java -->
