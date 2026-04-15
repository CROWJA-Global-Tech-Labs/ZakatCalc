# Zakat Calc

Zakat maal calculator — English default, Indonesian translated. Seasonal spikes around Ramadan drive both traffic and eCPM sharply higher, making this a reliably profitable niche.

## Logic
- Nisab = 85 g × gold price per gram (user-editable)
- Zakat = 2.5% of wealth when wealth ≥ nisab (haul assumed met)

## Stack
- Java 17, Material Components, ViewBinding
- AdMob SDK 23 + UMP SDK 2.2

## Play Store compliance
- [x] `allowBackup=false`, data-extraction rules exclude ads prefs
- [x] Privacy Policy screen in toolbar overflow
- [x] Only `INTERNET` + `ACCESS_NETWORK_STATE` permissions
- [x] English default strings + Indonesian translation
- [x] Interstitial gated by `AdGate` (no first-action, 60s cap) — fires on Calculate, a natural transition
- [ ] Add hosted privacy-policy URL to Play Console listing before publish
- [ ] Replace test AdMob unit IDs

## Monetization
- Banner always visible
- Interstitial on calculation result (gated). High Ramadan CPM makes this a strong seasonal earner.

## Roadmap
- v1.1: Zakat fitrah + zakat profesi tabs
- v1.2: Directory of zakat institutions with affiliate links
