package dev.commandkey;

enum Option {
    KEYS(true,"Use command keys","Right-click named sticks to edit or run their commands."),
    SHORTCUTS(true,"Command shortcuts","Run saved commands with keys assigned in the stick editor, even without holding a stick.",KEYS),
    OFFHAND(true,"Allow offhand keys","Turn off to keep an offhand key from taking over right-click.",KEYS),
    SUGGEST(true,"Command suggestions","Show vanilla suggestions and enable Tab completion in the editor.",KEYS),
    PREVIEW(true,"Shared book preview","Check whether a book command is likely to require confirmation.",KEYS),
    AUTO_ID(true,"Generate anvil IDs","Give each stick named command_key a fresh ID. When off, bare sticks share one binding. Custom IDs always work.");

    static final String TITLE = "Command Key";
    static final String FILE = "command-key-options.properties";
    final String label, help;
    final boolean initial;
    final Option parent;
    boolean enabled;

    Option(boolean initial, String label, String help) {
        this(initial,label,help,null);
    }

    Option(boolean initial, String label, String help, Option parent) {
        this.enabled = this.initial = initial;
        this.label = label;
        this.help = help;
        this.parent = parent;
    }

    static void apply() {  }
}
