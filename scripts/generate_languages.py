#!/usr/bin/env python3
"""Generate lang files for the 20 most-spoken languages (by total speakers).

Keys: enchantment.telekinesis.telekinesis (name), .desc (description).
Run: python3 scripts/generate_languages.py
"""
import json
from pathlib import Path

LANGS = {
    "en_us": ("Telekinesis", "Dropped items will be automatically placed into your inventory."),
    "zh_cn": ("念动力", "掉落的物品将自动放入您的物品栏。"),
    "hi_in": ("टेलीकाइनेसिस", "छोड़ी गई वस्तुएँ स्वचालित रूप से आपके इन्वेंटरी में डाल दी जाएँगी।"),
    "es_es": ("Telequinesis", "Los objetos soltados se colocarán automáticamente en tu inventario."),
    "fr_fr": ("Télékinésie", "Les objets lâchés seront automatiquement placés dans votre inventaire."),
    "ar_sa": ("حركية عن بعد", "ستتم إضافة العناصر المسقطة تلقائيًا إلى مخزونك."),
    "bn_bd": ("টেলিকাইনেসিস", "ফেলা আইটেমগুলো স্বয়ংক্রিয়ভাবে আপনার ইনভেন্টরিতে যুক্ত হবে।"),
    "pt_br": ("Telecinese", "Itens descartados serão colocados automaticamente em seu inventário."),
    "ru_ru": ("Телекинез", "Выпавшие предметы будут автоматически помещены в инвентарь."),
    "id_id": ("Telekinesis", "Item yang dibuang akan otomatis dimasukkan ke inventaris Anda."),
    "de_de": ("Telekinese", "Gefallene Gegenstände werden automatisch in Ihr Inventar gelegt."),
    "ja_jp": ("テレキネシス", "ドロップしたアイテムは自動的にインベントリに追加されます。"),
    "ko_kr": ("텔레키네시스", "떨어뜨린 아이템은 자동으로 인벤토리에 들어갑니다."),
    "it_it": ("Telecinesi", "Gli oggetti caduti verranno inseriti automaticamente nel tuo inventario."),
    "tr_tr": ("Telekinezi", "Düşürülen eşyalar otomatik olarak envanterinize eklenir."),
    "vi_vn": ("Thần giao vật dật", "Các vật phẩm rơi sẽ tự động được đưa vào túi đồ của bạn."),
    "pl_pl": ("Telekineza", "Upuszczone przedmioty zostaną automatycznie przeniesione do Twojego ekwipunku."),
    "uk_ua": ("Телекінез", "Випадені предмети автоматично потраплять до вашого інвентарю."),
    "ms_my": ("Telekinesis", "Item yang dijatuhkan akan dimasukkan secara automatik ke dalam inventori anda."),
    "nl_nl": ("Telekinese", "Gedropte items worden automatisch in je inventaris geplaatst."),
}

def main():
    out = Path("src/main/resources/assets/telekinesis/lang")
    out.mkdir(parents=True, exist_ok=True)
    for code, (name, desc) in LANGS.items():
        data = {
            "enchantment.telekinesis.telekinesis": name,
            "enchantment.telekinesis.telekinesis.desc": desc,
        }
        (out / f"{code}.json").write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {len(LANGS)} language files to {out}")

if __name__ == "__main__":
    main()
