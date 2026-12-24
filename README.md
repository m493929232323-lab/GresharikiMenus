# GresharikiMenus

Меню-плагин в духе DeluxeMenus с анимацией открытия (звук страницы → меню «собирается» по волне).

## Сборка

```
mvn package
```

Jar появится в `target/GresharikiMenus-1.0.0.jar`. Бросить в `plugins/`, перезапустить сервер.
Тестовое меню `menus/main.yml` создастся автоматически при первом запуске.

Проверка: `/gmenu open main` (алиас `/gm`).

## Хуки

- **Vault** — `[buy]` с деньгами, требование `has_money`
- **PlayerPoints** — `[buy] points:N`, требование `has_points`
- **LuckPerms** — экшен `[group] add|remove <группа> [сообщение]` (напрямую через API, без команд)
- **PlaceholderAPI** — все плейсхолдеры в текстах и лоре

При старте в логе видно, какие хуки подхватились. То же самое — `/gmenu`.

## Экшены

- `[message] текст` / `[msg]`
- `[player] команда` / `[command]` — от имени игрока
- `[console] команда` — от консоли
- `[broadcast] текст`
- `[open] id_меню`
- `[close]`
- `[sound] ИМЯ_ЗВУКА [громкость] [высота]`
- `[buy] money:N|points:N [сообщение об ошибке]` — при неудаче обрывает цепочку
- `[give] ПРЕДМЕТ [кол-во]`
- `[page] N` — переключить страницу
- `[group] add|remove группа [сообщение]` — выдача/снятие группы через LuckPerms (обрывает цепочку при ошибке)

## Форматы цветов

- `&#rrggbb` и `&x&r&r&g&g&b&b`
- `<#aabbcc>текст</#>` — сплошной hex
- `<#ff0000:#ffff00>текст</#>` — градиент по буквам
- Стандартные коды `&a`, `&l` и т.д.

## Структура меню

Меню лежат в `plugins/GresharikiMenus/menus/*.yml`, формат:

```yaml
gui_menus:
  main:
    title: "..."
    size: 27
    open_sound: "ITEM_BOOK_PAGE_TURN"
    base_delay: 10        # пауза после звука (тики)
    animation: true
    fill_item:
      material: GRAY_STAINED_GLASS_PANE
      name: " "
    items:
      item_id:
        slot: "0-8,13"    # слоты, диапазоны поддерживаются
        page: 1
        priority: 0       # меньше = главнее
        material: EMERALD
        amount: 1
        name: "..."
        lore: [...]
        enchantments: ["efficiency:5"]
        unbreakable: false
        hide_attributes: false
        delay: 5          # задержка появления (наша анимация)
        place_sound: "UI_BUTTON_CLICK"
        view_requirement: { type: permission, permission: gmenus.vip }
        click_requirement: { type: has_points, amount: 100 }
        deny_actions: [...]
        actions: [...]
```

## Команды и права

- `/gmenu open <id> [страница]` — открыть меню
- `/gmenu list` — список меню
- `/gmenu reload` — перезагрузка (право `gmenus.reload`)
