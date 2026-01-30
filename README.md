# PotatoChat 🥔

![Java](https://img.shields.io/badge/Java-8%2B-orange) ![Platform](https://img.shields.io/badge/Platform-Spigot%201.8%2B-blue) ![License](https://img.shields.io/badge/License-MIT-green)
[![English](https://img.shields.io/badge/Language-English-blue)](README.md) [![Русский](https://img.shields.io/badge/Язык-Русский-red)](README_ru.md)

**A lightweight, optimized, and customizable chat management solution.**
Designed to replace bloated chat plugins. Features channel management, newbie protection, and full modern color support (RGB/HEX) while keeping resource usage at a minimum.

---

## ✨ Features

*   **🚀 Highly Optimized:** Minimal resource usage, perfect for high-load servers (tested with spark!).
*   **📢 Dynamic Channels:** Create unlimited chat channels (Local, Global, Staff, etc.) distinguished by prefixes.
*   **🎨 Color Support:** Full support for Legacy colors (`&a`) and modern HEX colors (`&#RRGGBB`)
*   **🛡️ Newbie Protection:** Automatically blocks chat and PM commands for new players until they reach a specific playtime.
*   **⏱️ Anti-Spam:** Configurable cooldowns for each channel.
*   **🔗 Integration:** Seamless support for **Vault** (Prefixes/Suffixes) and **PlaceholderAPI**.
*   **🤖 Auto-Announcer:** Built-in broadcasting system with random or sequential messages.

---

## 📖 How to Use

### Step 1: Channels Setup
Configure your channels in `config.yml`. The plugin uses **prefixes** to determine where to send the message.
*   **No Prefix:** Sends to the default channel (usually Local)
*   **`!` Prefix:** Sends to Global chat (configurable)
*   **`@` Prefix:** Sends to Staff chat (configurable)

### Step 2: Permissions
Grant permissions to your groups.
*   `pchat.channel.global` -> To speak in global chat
*   `pchat.staff` -> To see and speak in staff chat
*   `pchat.rgb` -> To use HEX colors

### Step 3: Newbie Protection
By default, players with less than **10 minutes** of playtime cannot use:
*   Chat (Global/Local)
*   Private message commands (`/msg`, `/tell`, etc.)

---

## 🛠 Commands & Permissions

| Command | Description | Permission |
| :--- | :--- | :--- |
| `/pchat reload` | Reloads the configuration file | `pchat.admin` (default: OP) |

| Permission Node | Description | Default |
| :--- | :--- | :--- |
| `pchat.bypass.cooldown` | Bypasses channel cooldowns | OP |
| `pchat.bypass.newbie` | Bypasses newbie restrictions | OP |
| `pchat.color` | Allows standard color codes (`&`) | OP |
| `pchat.rgb` | Allows HEX color codes (`&#`) | OP |

---

## ⚙️ Configuration

The `config.yml` allows you to customize every aspect of the chat.

### Channel Configuration Example
```yaml
channels:
  local:
    format: "&7[L] {prefix}&r {player}&7: &f{message}"
    radius: 100     # Message visible within 100 blocks
    prefix: ""      # Default chat
    cooldown: 3

  global:
    format: "&a[G] {prefix}&r &c{player} {suffix}&7: &f{message}"
    radius: -1      # -1 = Global visibility
    prefix: "!"     # Trigger: "!Hello world"
    permission: "pchat.channel.global"
```

### Auto-Messages Example
```yaml
auto-messages:
  enabled: true
  interval: 300   # Seconds
  list:
    1: ["&aWelcome to the server!"]
    2: ["&bDon't forget to join our Discord."]
```

---

## 📥 Installation

1.  Ensure you are running **Spigot/Paper 1.8** or higher.
2.  Download the latest release `.jar`.
3.  Drop the file into your server's `/plugins` folder.
4.  (Optional) Install **Vault** and **PlaceholderAPI** for full functionality.
5.  Restart the server.

---

<p align="center">
Made with ❤️ and 🥔 by foxdevtime
</p>