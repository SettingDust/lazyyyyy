# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.16.8] - 2026-12-28
### :bug: Bug Fixes
- [`bb755a8`](https://github.com/SettingDust/lazyyyyy/commit/bb755a829f08c3f4b502ffb093fd240cffb89962) - retire stale renderer tables and preserve lazy resource loading *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.16.7] - 2026-12-28
### :sparkles: New Features
- [`d72730e`](https://github.com/SettingDust/lazyyyyy/commit/d72730e8f4fb14a1b7efd6fd0a3b234997ef7590) - **neoforge**: skip redundant tracer, highlight and sky rendering work *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.16.6] - 2026-12-28
### :sparkles: New Features
- [`3ddb960`](https://github.com/SettingDust/lazyyyyy/commit/3ddb9603237f6bcbeaf37abc1728717d930accc0) - **cache**: resolve indexed resource values on demand *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`96d5fb5`](https://github.com/SettingDust/lazyyyyy/commit/96d5fb5edb441a6f8b6f1f35a58a6b773cd863cd) - **forge**: bake GeckoLib animation files on first access *(commit by [@SettingDust](https://github.com/SettingDust))*

### :white_check_mark: Tests
- [`9cdf791`](https://github.com/SettingDust/lazyyyyy/commit/9cdf791d16a0fcf1e5b1739b702f0eae08af47cf) - probe GeckoLib animation baking across client reloads *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.16.5] - 2026-12-28
### :bug: Bug Fixes
- [`8f2c287`](https://github.com/SettingDust/lazyyyyy/commit/8f2c287e2447344ece3d79cafe970a9644b8218a) - **forge**: check Mixin interface before passing reader flags *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.16.4] - 2026-12-25
### :bug: Bug Fixes
- [`efb6e17`](https://github.com/SettingDust/lazyyyyy/commit/efb6e17588bdd697f2c23d2c3bd38fb8b60884e3) - **forge**: remove missing refmap reference *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`85e141d`](https://github.com/SettingDust/lazyyyyy/commit/85e141d1f3236e5e7c298f88feacf897c22b8fb8) - **forge**: default Mixin compatibility to 0.14.0 *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`e5513d8`](https://github.com/SettingDust/lazyyyyy/commit/e5513d80f3f9e008ef5b3fcf4792f729e2189ad4) - **mixin**: skip legacy MixinConfig layouts *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`9c74c87`](https://github.com/SettingDust/lazyyyyy/commit/9c74c875cdebfa31c6705ad79a98af3ac2a4a1e2) - **mixin**: reuse annotated resource redirects *(commit by [@SettingDust](https://github.com/SettingDust))*

### :white_check_mark: Tests
- [`7cde5c0`](https://github.com/SettingDust/lazyyyyy/commit/7cde5c03ad20f75b4fe7aa9a48c42b6ac2bb17fd) - **forge**: cover Mixin compatibility fixes together *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`f49f87d`](https://github.com/SettingDust/lazyyyyy/commit/f49f87dcb53c7b1c9c9c0ab702536a5f7f493f78) - **mixin**: focus Forge regression on missing targets *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.16.3] - 2026-12-18
### :bug: Bug Fixes
- [`f52cebe`](https://github.com/SettingDust/lazyyyyy/commit/f52cebe59d4883d201b9038deca6d555cb625512) - require Preloading Tricks 4.0.0 *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`259e526`](https://github.com/SettingDust/lazyyyyy/commit/259e52691fc2d34926b19ad3c639a0e1b5b3ea09) - **forge**: allow cancellable constructor returns *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`22d0696`](https://github.com/SettingDust/lazyyyyy/commit/22d069639806eb4a09f9cefcdc9c338321899721) - **mixin**: limit bytecode redirects to Forge *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.16.2] - 2026-12-17
### :bug: Bug Fixes
- [`39aae4c`](https://github.com/SettingDust/lazyyyyy/commit/39aae4c18b45f7073fdc4eade04fc18ca56e7368) - **forge**: replace Mixin after MixinBooster *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`cddc0b9`](https://github.com/SettingDust/lazyyyyy/commit/cddc0b9978fb01edeab6e7ef1dce68fd5f5712ec) - **botania**: load armor models on first use *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d8acdb5`](https://github.com/SettingDust/lazyyyyy/commit/d8acdb52a82742cf81e9d475ac3cb84e2a5b565a) - expose mod metadata to launchers *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`4e5aaf0`](https://github.com/SettingDust/lazyyyyy/commit/4e5aaf03ae46720a326fe5a3ac5d96de18186eaa) - **neoforge**: support ModernFix async rendering layers *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`83ebe6c`](https://github.com/SettingDust/lazyyyyy/commit/83ebe6c700de07d8416b8aca286934aae8664240) - require Preloading Tricks 3.8.2 on Forge-like loaders *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.16.1] - 2026-12-16
### :bug: Bug Fixes
- [`f69b7ef`](https://github.com/SettingDust/lazyyyyy/commit/f69b7efeaa10da55b5615b29764ed410951abf53) - **forge**: refresh lazy Structurize renderers *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`85d13f8`](https://github.com/SettingDust/lazyyyyy/commit/85d13f8062b9e5719695702eb41a384a2db30c49) - **startup**: restore Forge and NeoForge services *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`ccfc64c`](https://github.com/SettingDust/lazyyyyy/commit/ccfc64cf4b60cdb1c54320cbe815e4992d3cf746) - **build**: reuse NeoForge source selections *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.16.0] - 2026-12-15
### :bug: Bug Fixes
- [`366e6db`](https://github.com/SettingDust/lazyyyyy/commit/366e6dbd07dcdebdec7683c036efa3a6bd7ffa08) - **mixin**: use loader-supported bytecode lookup *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`0cfa76b`](https://github.com/SettingDust/lazyyyyy/commit/0cfa76bcdca702d3e6e6d661d2d45f2965351688) - select Minecraft sources by API version *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.15.0] - 2026-12-14
### :sparkles: New Features
- [`d0ef1d9`](https://github.com/SettingDust/lazyyyyy/commit/d0ef1d9f7e3a9ddb0443c2a9c49c0f6ed4e89137) - **faster-module-resolver**: implement *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`cb4ba0e`](https://github.com/SettingDust/lazyyyyy/commit/cb4ba0e337d72020848f346107bb06d93aade548) - **faster-mixin/forge**: replace mixin with fabric mixin *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d4d747b`](https://github.com/SettingDust/lazyyyyy/commit/d4d747bfaa8985eb969b36973b4b205811f94032) - **faster-mixin/forge**: runnable *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d5e8514`](https://github.com/SettingDust/lazyyyyy/commit/d5e85145ce088dd234b5010cc86bc37646e8d88f) - apply faster mixin for fabric & add feature config *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`1091dd2`](https://github.com/SettingDust/lazyyyyy/commit/1091dd29f6eccbf6cbfbaffcd72fcd30dfcda499) - **config**: add comments *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`b16521b`](https://github.com/SettingDust/lazyyyyy/commit/b16521b0f4e797d7d5bb8c153f5f7bc53a499b98) - **better_log4j_config.earlier_init**: implement *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`416265f`](https://github.com/SettingDust/lazyyyyy/commit/416265f42210acb2511606416b66242a8f5bc944) - add mixin config and plugin *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`258b29d`](https://github.com/SettingDust/lazyyyyy/commit/258b29df64dbb7236fe63c40e7bd65a64b851d79) - **faster-mixin**: add cache *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`90291ce`](https://github.com/SettingDust/lazyyyyy/commit/90291ce2aaee15c4d4dc70f0112bb6d531ca6f41) - **faster-mixin**: implement for forge and fabric *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`110fc9f`](https://github.com/SettingDust/lazyyyyy/commit/110fc9f3a6a49e6fff88f1f6b1210b93e8d1bfe5) - **faster-module-resolver**: add missing reads *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`f515fef`](https://github.com/SettingDust/lazyyyyy/commit/f515fefa799d65bdd81743889fd1bf95050f26f1) - add neoforge modlauncher implementation *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ea36ca1`](https://github.com/SettingDust/lazyyyyy/commit/ea36ca1eef2724f9ffb64a96935cb40edb99011f) - **faster-mixin**: cache work on forge *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`b105971`](https://github.com/SettingDust/lazyyyyy/commit/b1059715399f53afac850a0946a949b68aaa5fa0) - **pack-resources-cache**: implement *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`4dd0f7e`](https://github.com/SettingDust/lazyyyyy/commit/4dd0f7e1827099d4c38ae4efe2ecafc61f132ce3) - add FileSystemPathResolver with SPI support *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`61865c1`](https://github.com/SettingDust/lazyyyyy/commit/61865c14cb8521241d3db20bb2b526f0feb0b74e) - **pack-resources-cache**: add PathPackResources cache mixins *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0b2eb49`](https://github.com/SettingDust/lazyyyyy/commit/0b2eb4970e1fc1ccac700694ce9e69b92afc37d5) - **pack-resources-cache**: add DynamicTrees FlatTreeResourcePack cache support *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a4dced0`](https://github.com/SettingDust/lazyyyyy/commit/a4dced0d2eb93bf41ca29e8224d6a80731818a39) - **pack-resources-cache**: add DynamicTrees 1.21 *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`424e475`](https://github.com/SettingDust/lazyyyyy/commit/424e47572427526a2992ac5112bb528e5b8890d9) - **pack-resources-cache**: add support for `ModNioResourcePack` from fabric api *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`50315e4`](https://github.com/SettingDust/lazyyyyy/commit/50315e4e0523b2a841aa12de03862caf0396fa50) - **pack-resources-cache**: handle non-file source on forge *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a346cfe`](https://github.com/SettingDust/lazyyyyy/commit/a346cfe87da242679a2ab04a1be08f9afd68b4c4) - add fzzy-config dependency and improve build script *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`9679c04`](https://github.com/SettingDust/lazyyyyy/commit/9679c04244914fa00b10b9cbe189042a0f966e26) - **lazy-entity-renderers**: add synchronous map-proxy lazy renderer framework *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0358d59`](https://github.com/SettingDust/lazyyyyy/commit/0358d5994ec93153681c7c30e0b1897dc9f5e683) - add 1.26.1 target support *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`fd90f52`](https://github.com/SettingDust/lazyyyyy/commit/fd90f523663b4d883e259456e002da4a36d7e432) - compilble lazy entity renderers config *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d990bd8`](https://github.com/SettingDust/lazyyyyy/commit/d990bd8acc67319b1816d2f41f92eec0bdea4d5e) - persist resource pack indexes and integrate 1.21.1 pack views *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0851e98`](https://github.com/SettingDust/lazyyyyy/commit/0851e98056721f5fdd945d3efac9bd96c55f249e) - **mixin**: scope refmap lookup and preserve reader flags *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`64e7d76`](https://github.com/SettingDust/lazyyyyy/commit/64e7d76e374fd64e3c4f84267b13c09241506531) - **config**: add localized startup settings UI *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`681c6df`](https://github.com/SettingDust/lazyyyyy/commit/681c6dfb3108c69ed49366b4e4b13b5177655af0) - **renderer**: unify lazy renderer loading *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`73250d9`](https://github.com/SettingDust/lazyyyyy/commit/73250d98bb246b69c25616b380fefcdaee4a7d59) - **renderer**: extend async loading across versions *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`1ec7f27`](https://github.com/SettingDust/lazyyyyy/commit/1ec7f27a54915a0830fe107382ed76c68731ef5b) - put hashing bytes in sequential *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`cd56250`](https://github.com/SettingDust/lazyyyyy/commit/cd562506e970b2bc05c8c8e5e339a277972963a6) - duplicate packages in fabrid faster mixin *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`dab95b9`](https://github.com/SettingDust/lazyyyyy/commit/dab95b996017c3636c0242c0bd426a92790a0873) - **game**: remove fabric-only resource pack mixin from shared config *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`814bef4`](https://github.com/SettingDust/lazyyyyy/commit/814bef4e80a38f4f9724c8461fe8890b4b467f58) - **lazy-entity-renderers**: add version-specific renderer wrapping mixins *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3178115`](https://github.com/SettingDust/lazyyyyy/commit/3178115d921773cb3d7bd106a124caaa087c188f) - **fabric**: isolate Faster Mixin bootstrap *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`2a0e442`](https://github.com/SettingDust/lazyyyyy/commit/2a0e44279587c8545a0e88c2b2b11abb8c72ec37) - **build**: update Cloche and isolate Fabric deps *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`c10e78c`](https://github.com/SettingDust/lazyyyyy/commit/c10e78c728af617b6c23c5c0db4ac107898106e8) - **fabric**: use default adapter for static entries *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`29ff76c`](https://github.com/SettingDust/lazyyyyy/commit/29ff76c8e06761979ad00ea59e65e3f2899e30da) - **forge**: allow async renderers to add own layers *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a19b259`](https://github.com/SettingDust/lazyyyyy/commit/a19b259867f862afb26ad3748f61f0dbca2ac764) - **bootstrap**: isolate Forge and NeoForge modules *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`a77b9b3`](https://github.com/SettingDust/lazyyyyy/commit/a77b9b327a534457976d25ced8a14bcd2002f03e) - **faster-mixin**: save cache class async *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`92674ad`](https://github.com/SettingDust/lazyyyyy/commit/92674ad6600a1c996459edd356e24df0f4ed1668) - **resolver**: skip redundant module propagation *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`84399a4`](https://github.com/SettingDust/lazyyyyy/commit/84399a4eced0df94143341d546e07258ae77cd15) - **emf**: optimize animation parsing *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`1ac63b0`](https://github.com/SettingDust/lazyyyyy/commit/1ac63b0cd34c4df9ec3046465efdd23324ec07cc) - **renderer**: build lazy renderers asynchronously *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`25984fb`](https://github.com/SettingDust/lazyyyyy/commit/25984fbceb7b32b532403b6e3cbb41e9e80ffe6e) - **forge**: allocate listener slots on demand *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`e2c51d7`](https://github.com/SettingDust/lazyyyyy/commit/e2c51d78795cdd4b68960361ea6a10c6fa7d2d39) - copier from the template *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`754240e`](https://github.com/SettingDust/lazyyyyy/commit/754240e423f2ccd9681297e01a854813ef35f452) - structural config *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`fc359dd`](https://github.com/SettingDust/lazyyyyy/commit/fc359ddb6de186443f59ddee2090556bb96ecf3a) - rename the targets *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0484b71`](https://github.com/SettingDust/lazyyyyy/commit/0484b718518db4d5d8cdcfdf74ab8e112059b0c2) - **pack-resources-cache**: improve pack cache core architecture *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`90c1af5`](https://github.com/SettingDust/lazyyyyy/commit/90c1af5a5d521b5db1785d859e7b17cb6356aff0) - **build**: simplify container packaging and runtime variants *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`52d6043`](https://github.com/SettingDust/lazyyyyy/commit/52d604357cede962a4d662f703c8ad48249df549) - adapt template containers to ClocheDependencyHandler.container *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`6e1f1ce`](https://github.com/SettingDust/lazyyyyy/commit/6e1f1ce41c55d637f87e7bfcdf88c6cf4a416dcc) - **fabric**: relocate faster mixin container handling *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`e940f6b`](https://github.com/SettingDust/lazyyyyy/commit/e940f6bdfc1329d0aeef8fa4a9ea344003c07496) - **loader**: remove forge bootstrap adapters *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`98cda08`](https://github.com/SettingDust/lazyyyyy/commit/98cda08fd42a7a3f4f9c41206f9a91ad31f20161) - **build**: adopt cloche template layout *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`b14beed`](https://github.com/SettingDust/lazyyyyy/commit/b14beedc585f6ff17c33b268f48e4c82c12df013) - clean up Identifier.kt and improve formatting in various files *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`477b42e`](https://github.com/SettingDust/lazyyyyy/commit/477b42e9b36cd3e698c1e54806e3ce507dccb851) - align version source-set SPI *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`e20ff92`](https://github.com/SettingDust/lazyyyyy/commit/e20ff928c15ff16c63a5ff963bf75734921d041e) - **pack-cache**: share ZIP indexes across pack views *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`8579485`](https://github.com/SettingDust/lazyyyyy/commit/8579485c3424c555925b66af7653ac6177aa5754) - share pack indexes by root *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`bdfa361`](https://github.com/SettingDust/lazyyyyy/commit/bdfa361027e1289f128d4e196556b5121df6114b) - remove the resource pack cache *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`84e43f8`](https://github.com/SettingDust/lazyyyyy/commit/84e43f834b560b18ed62698effd4bcfe5fd7591f) - remove Mixin caches and test harnesses *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`bbe358e`](https://github.com/SettingDust/lazyyyyy/commit/bbe358eea019d320267c335bd01b8a59959e51bf) - **version**: match Minecraft versions with predicates *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`93633d7`](https://github.com/SettingDust/lazyyyyy/commit/93633d74dab48ec0d0980042252f066bfc1710e6) - **legacy**: remove replaced renderer integrations *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`adbc058`](https://github.com/SettingDust/lazyyyyy/commit/adbc05858eea9ecdfe21d85d20c1b35515604a87) - **forge**: use annotated ListenerList hooks *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`449d6cd`](https://github.com/SettingDust/lazyyyyy/commit/449d6cd03d3bc231b87f4a018f922e350f5fca33) - move libs out *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`9c67013`](https://github.com/SettingDust/lazyyyyy/commit/9c67013a2c04dbe1b1161bad7a58dcb5f0f29503) - update build config, mixin registrations, and plugin *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`88ee250`](https://github.com/SettingDust/lazyyyyy/commit/88ee2506e298182e6b0f08fa6cc3ab698e728135) - bump copier template *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`cba30dc`](https://github.com/SettingDust/lazyyyyy/commit/cba30dc0d6f344e2360dbbe557828e828e71233a) - update CI workflow names and rename version source directories *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`4e0ccc9`](https://github.com/SettingDust/lazyyyyy/commit/4e0ccc9527366fd0173aa3b390f6780ccba31951) - **dev**: update Gradle debug settings *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7e51160`](https://github.com/SettingDust/lazyyyyy/commit/7e51160451000f5e7b97ab5af0ab942b16a60add) - add editor configuration *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`f9e74a8`](https://github.com/SettingDust/lazyyyyy/commit/f9e74a8e05c1168a98a6a027e415e3c1a5060e41) - remove ClassNode context snapshot *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`e7bac35`](https://github.com/SettingDust/lazyyyyy/commit/e7bac359adae5a0a1d955bf5744876887effe937) - **renderer**: commit adjacent build and cleanup changes *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ddb038d`](https://github.com/SettingDust/lazyyyyy/commit/ddb038d08070c1ac8a16fb55323ced494c464037) - remove renderer benchmarks and stale links *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`c28dee6`](https://github.com/SettingDust/lazyyyyy/commit/c28dee6f92646f073f742958f05175be0409f469) - remove legacy lexforge and xplat projects *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.19] - 2025-09-19
### :bug: Bug Fixes
- [`0f93d0e`](https://github.com/SettingDust/lazyyyyy/commit/0f93d0e3bfd3570fcc3c78378be735bc32837f59) - **pack-resources-cache**: avoid freeze caused by `ClosedFileSystemException` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.18] - 2025-09-16
### :bug: Bug Fixes
- [`314bc3d`](https://github.com/SettingDust/lazyyyyy/commit/314bc3dadc2599e8a386473754aa1a57ccb36fbe) - **pack-resources-cache**: avoid crash when packs isn't using directory path *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.17] - 2025-07-28
### :bug: Bug Fixes
- [`6a5904e`](https://github.com/SettingDust/lazyyyyy/commit/6a5904eafa243eebc038c8a00184275fa869b6b8) - **yacl/lazy_animated_image**: compat with `structurify` again *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.16] - 2025-07-27
### :sparkles: New Features
- [`7cc3b74`](https://github.com/SettingDust/lazyyyyy/commit/7cc3b743994ddffb93617c2a8de9e2df9300bfec) - **lazy-entity-renderers**: compat with `joy of painting` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.15] - 2025-07-07
### :bug: Bug Fixes
- [`609a295`](https://github.com/SettingDust/lazyyyyy/commit/609a295616f3ab5917240d363ce0bbbcb0921f2e) - **lazy-entity-renderers**: compat with `Habitat` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.14] - 2025-07-02
### :bug: Bug Fixes
- [`6982356`](https://github.com/SettingDust/lazyyyyy/commit/69823563ba9880e5d4a6c89f8c0d86f9e35a20dc) - **lazy-entity-renderers**: compat with `Rubinated Nether` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.13] - 2025-06-17
### :sparkles: New Features
- [`38e7f56`](https://github.com/SettingDust/lazyyyyy/commit/38e7f568d38bdec12d64dd314854e980c363565f) - **yacl/lazy_animated_image**: compat with `structurify` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.12] - 2025-05-17
### :recycle: Refactors
- [`85c84e6`](https://github.com/SettingDust/lazyyyyy/commit/85c84e66e8df6b9353fe5ae77ca38d1295c2a014) - **lexforge/core**: rewrite the mixin injection *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.11] - 2025-05-10
### :bug: Bug Fixes
- [`5bf5c00`](https://github.com/SettingDust/lazyyyyy/commit/5bf5c009eca103d44838b913500f40ec53fbc768) - **pack-resources-cache**: fix builtin pack won't be loaded *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.10] - 2025-05-10
### :bug: Bug Fixes
- [`e3dfe53`](https://github.com/SettingDust/lazyyyyy/commit/e3dfe53076492ba47002dbc105a3c4b79f80649b) - correct the loader prefir for BadOptimizations *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`e633b09`](https://github.com/SettingDust/lazyyyyy/commit/e633b0901a267d6a94f458dda07c4ebbd237e949) - **lazy-entity-renderers**: add exception handler for coroutine *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.9] - 2025-05-09
### :bug: Bug Fixes
- [`263d323`](https://github.com/SettingDust/lazyyyyy/commit/263d3231cd8b5e67ddf336e4954c8846fbe002cc) - **lazy-entity-renderers**: allow mods use add layer event to modify the renderers *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.8] - 2025-05-09
### :bug: Bug Fixes
- [`294a710`](https://github.com/SettingDust/lazyyyyy/commit/294a7107a7d58a0ba0696b587bfa3b39f6b22569) - **lazy-entity-renderers**: `UnsupportedOperationException` when mod overwrite the renderers field ith immutable map *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.7] - 2025-05-09
### :bug: Bug Fixes
- [`d6e4f52`](https://github.com/SettingDust/lazyyyyy/commit/d6e4f52bb0cba42476b4287e2f2c2bd3940e9624) - BadOptimizations package name has loader prefix *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.6] - 2025-05-07
### :bug: Bug Fixes
- [`8e549b8`](https://github.com/SettingDust/lazyyyyy/commit/8e549b8dcf37231ec6262ac2aefc8b6848eaa594) - use mixin squared for cancel mixins from ModernFix and BadOptimizations *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.5] - 2025-05-07
### :bug: Bug Fixes
- [`82f4e4f`](https://github.com/SettingDust/lazyyyyy/commit/82f4e4fa6764384b50a356a1462c21e22de3454b) - **pack-resources-cache**: use full 128 hash for cache *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7455c10`](https://github.com/SettingDust/lazyyyyy/commit/7455c10d99d5afce95ccf3d0daac7489be8abe8f) - re-generate cache when missing roots in cache *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.4] - 2025-05-06
### :bug: Bug Fixes
- [`63033c5`](https://github.com/SettingDust/lazyyyyy/commit/63033c5511d6394aded02b3fd0340cda10553ebe) - disable modernfix dynamic entity renderers when use lazy entity renderers *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.3] - 2025-04-29
### :bug: Bug Fixes
- [`8b054c0`](https://github.com/SettingDust/lazyyyyy/commit/8b054c0c8d7ffa4591e3b33f196a45e2b82fa2ef) - **lazy-entity-renderers**: fix mixin remap *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`469441f`](https://github.com/SettingDust/lazyyyyy/commit/469441f6b8b910e62568369ed433ba9ef2963c27) - **lazy-entity-renderers**: avoid curios load the renderers multiple times *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.2] - 2025-04-29
### :bug: Bug Fixes
- [`37cd642`](https://github.com/SettingDust/lazyyyyy/commit/37cd64223764306e6ee0c5a124905a49ebae6f38) - **lazy-entity-renderers**: fix crash when render botania armor *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a2d01f0`](https://github.com/SettingDust/lazyyyyy/commit/a2d01f09441089321bd01176ba2e23d6d0f01d9f) - **lazy-entity-renderers**: avoid duplicate add layers to player renderers *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.1] - 2025-04-27
### :bug: Bug Fixes
- [`8912fa0`](https://github.com/SettingDust/lazyyyyy/commit/8912fa0a3c2c7e1edc33d012549d305986e144ae) - **pack-resources-cache**: use java gzip since apache compress isn't exists in Minecraft libraries *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.14.0] - 2025-04-27
### :sparkles: New Features
- [`b3b6582`](https://github.com/SettingDust/lazyyyyy/commit/b3b65821883ff5778f86e3efcca914c2543c9636) - **jitl**: avoid crash if can't connect to GitHub *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0b931c9`](https://github.com/SettingDust/lazyyyyy/commit/0b931c9453ea53567f2389d67a0c9c50c6ee22ba) - **nuclear_craft**: optimize texture util *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`02302e3`](https://github.com/SettingDust/lazyyyyy/commit/02302e3d69b0fa627cda6ba006f13e778e24787f) - **lazy_model_bake**: refined storage and cable tiers supporting modernfix lazy model baking api *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a3aa819`](https://github.com/SettingDust/lazyyyyy/commit/a3aa81931a8090109a7e04951fecf7202aa1578b) - **lazy-entity-renderers**: support spectrum skull blocks *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`025eef2`](https://github.com/SettingDust/lazyyyyy/commit/025eef2a5e8d6ec506075c541450221f59872120) - **lazy-entity-renderers**: avoid null pointer with tenshilib *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a507674`](https://github.com/SettingDust/lazyyyyy/commit/a507674eb2bf9c4edf744f26a9658ab1b686f63e) - **lazy-entity-renderers**: don't trim off the player renderers for better compat with mods *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`1f20d05`](https://github.com/SettingDust/lazyyyyy/commit/1f20d05ea3d91209b81644d853b38764b714ee13) - **lazy_model_bake**: avoid crash since MixinConstraints multiple annotation has issue *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3e39129`](https://github.com/SettingDust/lazyyyyy/commit/3e39129da590994522f0a8a723be4f64b20a3680) - **lazy-entity-renderers**: wrong mixin priority causing renderers empty *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`1bedbf8`](https://github.com/SettingDust/lazyyyyy/commit/1bedbf847f7f13ff9d639004ebf38ec78874a5ef) - **pack-resources-cache**: limit the cache size for pack disk cache for less memory *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`0eae0ab`](https://github.com/SettingDust/lazyyyyy/commit/0eae0ab87aa4a127e4c109ff9bf67afed09d3569) - **pack-resources-cache**: calc the hash correctly *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.13.2] - 2025-04-12
### :bug: Bug Fixes
- [`b4ef52a`](https://github.com/SettingDust/lazyyyyy/commit/b4ef52a711723e74843b3adb1acf8a0b3389a67b) - **pack-resources-cache**: root can be null *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.13.1] - 2025-04-12
### :bug: Bug Fixes
- [`d1ca5ef`](https://github.com/SettingDust/lazyyyyy/commit/d1ca5ef30e35fb789a9a732bef0914a322de7f63) - **pack-resources-cache**: namespace root logic wrong *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.13.0] - 2025-04-12
### :sparkles: New Features
- [`21442bc`](https://github.com/SettingDust/lazyyyyy/commit/21442bcc97e2025f2d2b723a9b608e5f1d8e72fa) - **simply_swords/faster_config**: tweak simply swords config loading *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.12.0] - 2025-04-12
### :sparkles: New Features
- [`644fdd0`](https://github.com/SettingDust/lazyyyyy/commit/644fdd0b60a38473586c9b78a58a29233349307a) - **ice_and_fire/faster_model_loading**: tweak ice and fire model loading *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`1b4df5d`](https://github.com/SettingDust/lazyyyyy/commit/1b4df5dd3608be48e8a9ca7d85f6fadd039d8e35) - avoid minecraft blaming platform service when missing dependencies *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`33d28f1`](https://github.com/SettingDust/lazyyyyy/commit/33d28f1ab4c6a9cd8b1bc92bb44b9cf7d4280168) - rename the `isPlatformServiceFailedToLoad` to `minecraftHasEarlyError` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.11.2] - 2025-04-11
### :bug: Bug Fixes
- [`43d02ea`](https://github.com/SettingDust/lazyyyyy/commit/43d02ea24506d4aafc5e17be41f19081a8e38637) - **pack-resources-cache**: add hash to cache name since data pack and resource pack can have the same name *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`527aa79`](https://github.com/SettingDust/lazyyyyy/commit/527aa792225da222ea48d20a9af73579cdc72b9d) - **pack-resources-cache**: avoid crash when missing root to work with vanilla pack *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`72a12ab`](https://github.com/SettingDust/lazyyyyy/commit/72a12abc6d61715fafdff0f4b79dbbb0ad52ee4c) - **deps**: bump net.bytebuddy:byte-buddy-agent from 1.17.4 to 1.17.5 *(commit by [@dependabot[bot]](https://github.com/apps/dependabot))*
- [`c9fa389`](https://github.com/SettingDust/lazyyyyy/commit/c9fa389aa44ee5d8956a40ee622fc76f615d1188) - **pack-resources-cache**: needn't to pass the root *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a9a2d3e`](https://github.com/SettingDust/lazyyyyy/commit/a9a2d3e42c33eb3024004264d59a5668ab200a01) - **pack-resources-cache**: use hex for hash *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.11.1] - 2025-04-10
### :bug: Bug Fixes
- [`f8271f3`](https://github.com/SettingDust/lazyyyyy/commit/f8271f30c9c475d1dfc44102da876ded56b5a67d) - disable badoptimization features in apply *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.11.0] - 2025-04-10
### :sparkles: New Features
- [`f002f80`](https://github.com/SettingDust/lazyyyyy/commit/f002f80f11e257e2527a00eb0216498256289d9b) - **pack-resources-cache**: add cache by hash *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`cff12dd`](https://github.com/SettingDust/lazyyyyy/commit/cff12ddb708790519174b337a659c90db6867f9b) - **pack-resources-cache**: add disk cache for forge packs *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`cadf4b0`](https://github.com/SettingDust/lazyyyyy/commit/cadf4b0a1ab6a8dc7c25f9aded5480af564bff08) - **pack-resources-cache**: don't cache twice *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7d64378`](https://github.com/SettingDust/lazyyyyy/commit/7d6437823d4901e487fbf35572f53103771065cc) - **pack-resources-cache**: cache the vanilla pack *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`662b71e`](https://github.com/SettingDust/lazyyyyy/commit/662b71eaa18d40cb2ec7e6a56309d3b9bd43d9c9) - **pack-resources-cache**: cache in concurrent *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`8aa10dd`](https://github.com/SettingDust/lazyyyyy/commit/8aa10dd069942371c29fa16773c3305c8e0163be) - **pack-resources-cache**: close the cache stream *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3fec18a`](https://github.com/SettingDust/lazyyyyy/commit/3fec18ac8d2527c09f034ef50f86d4939e21ec8e) - **pack-resources-cache**: check all completed in `getNamespaces` since the scope may be cancelled *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d72bf7c`](https://github.com/SettingDust/lazyyyyy/commit/d72bf7cea2ff34761ece819dedd524a59eb32c81) - **pack-resources-cache**: catch the cancellation exception *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a36c6f9`](https://github.com/SettingDust/lazyyyyy/commit/a36c6f9eacbbfde22f3ebd59c07300e514ad1175) - **pack-resources-cache**: add pack to cache name for compat with mods including multiple packs *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`edf0581`](https://github.com/SettingDust/lazyyyyy/commit/edf0581ff65ce10adb064c2525ce6ce605385b60) - **pack-resources-cache**: save the relative path instead of absolute path *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`cd7e983`](https://github.com/SettingDust/lazyyyyy/commit/cd7e98314dee9155aed2b5f2e1fc4ca15658c6c7) - **pack-resources-cache**: serialize the hashcode *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5272216`](https://github.com/SettingDust/lazyyyyy/commit/52722164a8f8124100f07c32009f7df77bd66a02) - **pack-resources-cache**: strict json format & re cache when error *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ae0e7e8`](https://github.com/SettingDust/lazyyyyy/commit/ae0e7e80b2e141d05865d9b66779fcf31d34e502) - **pack-resources-cache**: avoid ignoring the other roots' directoryToFiles *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`56b6b85`](https://github.com/SettingDust/lazyyyyy/commit/56b6b851b86952a0b29f3e819553b2793e8291a9) - **pack-resources-cache**: lock the cache before cache *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`c0540e6`](https://github.com/SettingDust/lazyyyyy/commit/c0540e6b5543f4daf05523110124f5e4ebbb6c05) - **pack-resources-cache**: close the cache when pack closing *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`ff8b35f`](https://github.com/SettingDust/lazyyyyy/commit/ff8b35f2dcc69ca0a32c4cc015bc62ca0020e412) - **pack-resources-cache**: respect the root of the cache *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3997ae7`](https://github.com/SettingDust/lazyyyyy/commit/3997ae7c57967e747b26881a81e7a67a5d4df01b) - **pack-resources-cache**: use platform service for get file system hash *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ea2e28f`](https://github.com/SettingDust/lazyyyyy/commit/ea2e28f03f95b33cc59e003c965dfcce571018a5) - **pack-resources-cache**: use hash4j and long hash *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`95bf244`](https://github.com/SettingDust/lazyyyyy/commit/95bf244618e25f5f24354df3de09ce0e50ef491e) - **pack-resources-cache**: use another map for root of paths *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.10.0] - 2025-04-06
### :sparkles: New Features
- [`f680601`](https://github.com/SettingDust/lazyyyyy/commit/f68060140e7680abee7ce6a3a1bd295d3bec54a2) - **wood-good**: faster config *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.9.0] - 2025-04-05
### :sparkles: New Features
- [`f3b805d`](https://github.com/SettingDust/lazyyyyy/commit/f3b805d308c1f107f932a747d1fe2f31597c0970) - cancel c2me `MixinUtil` *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`25473b9`](https://github.com/SettingDust/lazyyyyy/commit/25473b9334a993f5591ebe329aebd1a5eb57e227) - **pack-resources-cache**: fix the dynamic trees pack support *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d66bdb9`](https://github.com/SettingDust/lazyyyyy/commit/d66bdb97572375715e5705c785f30dc8c85169b8) - **pack-resources-cache**: randomly crash relating to concurrent hash map get is overlapping *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`9448d66`](https://github.com/SettingDust/lazyyyyy/commit/9448d66078a078c94c01ef9c078fa4eb1f9ebe11) - **pack-resources-cache**: filter out file for namespaces *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`cc24468`](https://github.com/SettingDust/lazyyyyy/commit/cc2446845f522c15ed104a9d13563d9f5b5cbd59) - **pack-resources-cache**: avoid switch coroutine context *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7c71e42`](https://github.com/SettingDust/lazyyyyy/commit/7c71e42dd49ab48086c0bfee90b86a585410eca0) - **pack-resources-cache**: wait for files being added instead of find it *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ba5043e`](https://github.com/SettingDust/lazyyyyy/commit/ba5043e088fc72f7e14d8edee821cbad170e91c2) - **pack-resources-cache**: lesser race *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`f2252d9`](https://github.com/SettingDust/lazyyyyy/commit/f2252d96d9e7697edd3cd14a2fdc02af7db959c0) - **pack-resources-cache**: reduce coroutine scope allocate *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a70d8af`](https://github.com/SettingDust/lazyyyyy/commit/a70d8af0b0810b88c293fc548c304e5387eab81c) - **pack-resources-cache**: add faster path for `getOrWait` *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`f595372`](https://github.com/SettingDust/lazyyyyy/commit/f5953727279e4e8d6839f320d065a4fb5cef75d5) - **pack-resources-cache**: loading pack cache complete *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`424eaa9`](https://github.com/SettingDust/lazyyyyy/commit/424eaa90068d0886e6050a776077530b9f46f85f) - **deps**: bump net.bytebuddy:byte-buddy-agent from 1.17.1 to 1.17.2 *(commit by [@dependabot[bot]](https://github.com/apps/dependabot))*
- [`945f3bd`](https://github.com/SettingDust/lazyyyyy/commit/945f3bdd020d1bc6994a3e7daf55d4086851b13d) - simply mod path in locator *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ccc43be`](https://github.com/SettingDust/lazyyyyy/commit/ccc43be3b0e410959c4eda39a429190dfd6c7a14) - **pack-resources-cache**: remove warn time since it's not referable *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a9f9046`](https://github.com/SettingDust/lazyyyyy/commit/a9f9046e2613dbcec5d32b5fc5fe62424911da77) - avoid duplicate mixin configure for the other mods *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`577c81d`](https://github.com/SettingDust/lazyyyyy/commit/577c81d620f3161cf7d421942fdda257986d740f) - add dispatcher *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`08917ef`](https://github.com/SettingDust/lazyyyyy/commit/08917efd24c8c0b4fcd58e3a79f5695d3e1578ff) - **pack-resources-cache**: reduce the handler instances *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`6d92d31`](https://github.com/SettingDust/lazyyyyy/commit/6d92d31893a50d367412c26b9552815680b60ade) - **lazy-entity-renderers**: add coroutine name for renderer loaded *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`fa670e8`](https://github.com/SettingDust/lazyyyyy/commit/fa670e85656f2bc767cd66aca8a639fb12d73d1e) - add more `IfModLoaded` *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`46eae3f`](https://github.com/SettingDust/lazyyyyy/commit/46eae3f47c09f56ad86abfe55b6ea689b455880a) - **deps**: bump net.bytebuddy:byte-buddy-agent from 1.17.1 to 1.17.4 *(PR [#45](https://github.com/SettingDust/lazyyyyy/pull/45) by [@dependabot[bot]](https://github.com/apps/dependabot))*
- [`ccc7a52`](https://github.com/SettingDust/lazyyyyy/commit/ccc7a5208d2634eb09e89606e92fd29bee9f87f4) - **pack-resources-cache**: move the file consumer *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.12] - 2025-04-03
### :bug: Bug Fixes
- [`481bf2e`](https://github.com/SettingDust/lazyyyyy/commit/481bf2ee95907a205e5e4789ed8af4445a49bd08) - **pack-resources-cache**: wrong separator for directories *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.11] - 2025-03-27
### :wrench: Chores
- [`2dbcf64`](https://github.com/SettingDust/lazyyyyy/commit/2dbcf64638ad34c1f97e0f4024ee561c6dfa4d51) - **async-model-baking**: disable by default since it's lagging fps *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.10] - 2025-03-27
### :bug: Bug Fixes
- [`a3f9555`](https://github.com/SettingDust/lazyyyyy/commit/a3f95559b7f286dc987ba97f0d2e47cb6f3d4cc1) - **lazy-entity-renderers**: fast path when the renderer loaded *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5a7e149`](https://github.com/SettingDust/lazyyyyy/commit/5a7e1492fb20f63693429ccda45808be6a5b8da4) - **lazy-entity-renderers**: player slim model render as default *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`ce1d7f3`](https://github.com/SettingDust/lazyyyyy/commit/ce1d7f381041c328e32be0b8562d5a2e5544fd63) - **mixin**: add more `IfModLoaded` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.9] - 2025-03-25
### :bug: Bug Fixes
- [`f73c42d`](https://github.com/SettingDust/lazyyyyy/commit/f73c42d5bdf1d7e1ba4a0e473f09132bdda8adcd) - **lazy-entity-renderers**: concurrent modification exception with player renderers *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.8] - 2025-03-24
### :bug: Bug Fixes
- [`4afb463`](https://github.com/SettingDust/lazyyyyy/commit/4afb46390eecc533122cf9577d625d8c8bdb9ceb) - **mixin**: avoid minecraft blame my mod *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.7] - 2025-03-23
### :bug: Bug Fixes
- [`aca0e4d`](https://github.com/SettingDust/lazyyyyy/commit/aca0e4d3df806728399743014553cf7a243b80d6) - **lazy-entity-renderers**: fps drop when rendering block entities *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`74058bd`](https://github.com/SettingDust/lazyyyyy/commit/74058bdbbc318dc621a2d0b5807a111c144fc13b) - move the utils *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.6] - 2025-03-08
### :sparkles: New Features
- [`8b1ac8f`](https://github.com/SettingDust/lazyyyyy/commit/8b1ac8f48484cec8633eff32502b66ce5ef6c12e) - **lazy-entity-renderers**: compat with cloud storage *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.5] - 2025-03-08
### :bug: Bug Fixes
- [`17b57c1`](https://github.com/SettingDust/lazyyyyy/commit/17b57c1b7653405739aa759031a5f988f7dbb39a) - mixin failed when modern fix mixin plugin load after *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.4] - 2025-03-07
### :bug: Bug Fixes
- [`61d2b68`](https://github.com/SettingDust/lazyyyyy/commit/61d2b6849b9e1a3231bbbd37cce938f763b4862d) - **lazy-entity-renderers**: emf fix forget to mark the field as mutable *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`a549d06`](https://github.com/SettingDust/lazyyyyy/commit/a549d06f491730183c6852a86a2b362c8c370f22) - **faster-module**: lesser error when no runtime agent *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`c882479`](https://github.com/SettingDust/lazyyyyy/commit/c882479646f6e4725cd7bb9c3652d55dd37f38f1) - **faster-mixin**: rename package *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.3] - 2025-03-05
### :bug: Bug Fixes
- [`65e7cb5`](https://github.com/SettingDust/lazyyyyy/commit/65e7cb523fb10cf0f7c5301f3cbc9caf95c58c27) - **lazy-entity-renderers**: fix `entity_model_features` crash when crash by concurrent *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.2] - 2025-03-04
### :bug: Bug Fixes
- [`f779f3d`](https://github.com/SettingDust/lazyyyyy/commit/f779f3d838e269c23e423618d3388a728b742122) - crash if newer mixin extras in environment *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`1c07e08`](https://github.com/SettingDust/lazyyyyy/commit/1c07e08683459231207b5a5a5ba36fdd24149d6d) - **puzzleslib**: correct the filename and package *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a82a54a`](https://github.com/SettingDust/lazyyyyy/commit/a82a54a5dc879e9a264b6ecda99c3017a02dbb5f) - bumo mixinconstraints *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.1] - 2025-03-03
### :wrench: Chores
- [`384a3ea`](https://github.com/SettingDust/lazyyyyy/commit/384a3ea8b5a2fe70bd095f8fead9698a72f8eb9e) - bumo mixinconstraints *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.8.0] - 2025-02-26
### :sparkles: New Features
- [`e4d8bc5`](https://github.com/SettingDust/lazyyyyy/commit/e4d8bc53a8e50c999a58f35c83fc7b6e7735b8aa) - **puzzleslib**: replace the model baking event invoker with fabric api *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`0bf0946`](https://github.com/SettingDust/lazyyyyy/commit/0bf0946f1e6d2a63008c4b5535a8e0ade6b470ff) - replace cast with extension *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.14] - 2025-02-19
### :bug: Bug Fixes
- [`a02c3b0`](https://github.com/SettingDust/lazyyyyy/commit/a02c3b0f1e6acc63d02dc81afb603eb7f5933ad2) - **async-model-baking**: crash with mods accessing children field of model part *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.13] - 2025-02-17
### :sparkles: New Features
- [`dbf5ac0`](https://github.com/SettingDust/lazyyyyy/commit/dbf5ac03047cd837f0d92764731a41100003250e) - **lazy-entity-renderers**: disable badoptimizations renderer cache *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.12] - 2025-02-17
### :bug: Bug Fixes
- [`9125803`](https://github.com/SettingDust/lazyyyyy/commit/9125803aba74af5878f167150a8fd6942d035fcc) - **pack-resources-cache**: rare concurrent crash when cache packs *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`b266a01`](https://github.com/SettingDust/lazyyyyy/commit/b266a01d51db53ff804e56432b1e9e64125b66ea) - **lazy-entity-renderers**: crash with more mob variants *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`272766f`](https://github.com/SettingDust/lazyyyyy/commit/272766faa8b789adbe180e29088e3688a88c44a0) - **lazy-entity-renderers**: forge entity render dispatcher isn't applied *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a2bb866`](https://github.com/SettingDust/lazyyyyy/commit/a2bb8660634677d0b32d2e4643f7aece687edc4b) - **lazy-entity-renderers**: assign correct renderers to lazyyyyy *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`2cb04c1`](https://github.com/SettingDust/lazyyyyy/commit/2cb04c1745ad1ffed25658ac3bf10c443671370e) - **deps**: bump net.bytebuddy:byte-buddy-agent from 1.17.0 to 1.17.1 *(commit by [@dependabot[bot]](https://github.com/apps/dependabot))*


## [0.7.11] - 2025-02-16
### :bug: Bug Fixes
- [`7a9a178`](https://github.com/SettingDust/lazyyyyy/commit/7a9a1789edc5966f23c4f8981ab64f019f3d9b28) - **lazy-entity-renderers**: avoid concurrent modification when iterate renderers in add layer *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.10] - 2025-02-16
### :bug: Bug Fixes
- [`05a9947`](https://github.com/SettingDust/lazyyyyy/commit/05a99471769ebb1e97bd9a460956f22392c551ef) - forge path pack mixin work for subclass again *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.9] - 2025-02-16
### :sparkles: New Features
- [`4029073`](https://github.com/SettingDust/lazyyyyy/commit/40290735f0f22578d7a5883e17e999c615334f58) - **weaponmaster**: optimize the initialize *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7a30879`](https://github.com/SettingDust/lazyyyyy/commit/7a308799f20bb90d3d7724a1dca5436260f54f46) - **pack-resources-cache**: support dynamic trees trees pack *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`3fac76f`](https://github.com/SettingDust/lazyyyyy/commit/3fac76f96c5d1a40b02b77c624f8abe53ea0e07a) - **deps**: bump net.bytebuddy:byte-buddy-agent from 1.16.1 to 1.17.0 *(commit by [@dependabot[bot]](https://github.com/apps/dependabot))*
- [`66b584a`](https://github.com/SettingDust/lazyyyyy/commit/66b584a8d93abfae40d9ce8c576d03298f99b536) - **almost-unified**: try to optimize duplicate calculate *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.8] - 2025-01-23
### :bug: Bug Fixes
- [`4fbc880`](https://github.com/SettingDust/lazyyyyy/commit/4fbc8808dc1285db057216c92a0a3d4acadcdf84) - **lazy-entity-renderers**: avoid concurrent modification exception when render layers *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ba35c45`](https://github.com/SettingDust/lazyyyyy/commit/ba35c45611fbf154cb521ebd3c6fd0e0390f7c19) - **lazy-entity-renderers**: wrong type argument *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.6] - 2025-01-20
### :bug: Bug Fixes
- [`a468d68`](https://github.com/SettingDust/lazyyyyy/commit/a468d68a293cbd8b3e8b86e410df7484c2f70459) - **lazy-entity-renderers**: crash with invalid mixin *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.5] - 2025-01-20
### :bug: Bug Fixes
- [`189f865`](https://github.com/SettingDust/lazyyyyy/commit/189f86575b6da50da1904beee7cb2aa7c9819898) - **lazy-entity-renderers**: crash with EMF for concurrent model loading *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`6910264`](https://github.com/SettingDust/lazyyyyy/commit/691026457c15c66166e11a5cc01a90300f1fda13) - **deps**: bump net.bytebuddy:byte-buddy-agent from 1.5.11 to 1.15.11 *(commit by [@dependabot[bot]](https://github.com/apps/dependabot))*


## [0.7.4] - 2025-01-14
### :bug: Bug Fixes
- [`668c3fd`](https://github.com/SettingDust/lazyyyyy/commit/668c3fd09eccd266689324885be43d97905ed3ce) - **lazy-entity-renderers**: compat with taniwha *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.3] - 2025-01-12
### :bug: Bug Fixes
- [`144fc07`](https://github.com/SettingDust/lazyyyyy/commit/144fc07e48af0db0cc88aa986f6f4cfd68d91d7b) - **lazy-entity-renderers**: compat with what_are_you_voting_for_2023 *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.2] - 2025-01-11
### :bug: Bug Fixes
- [`afd8286`](https://github.com/SettingDust/lazyyyyy/commit/afd8286d8eb0e5243d2d8212c25b13dc829e1b80) - handle the conflicting in mixin plugin *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`4fe2578`](https://github.com/SettingDust/lazyyyyy/commit/4fe257898a98e96e1570389370dce9338bebb762) - **pack-resources-cache**: simply the cache *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.1] - 2025-01-11
### :bug: Bug Fixes
- [`38f0f15`](https://github.com/SettingDust/lazyyyyy/commit/38f0f15ba76776b9f767c20a153410ad08701aaa) - **lazy-entity-renderers**: add workaround to Embeddium + Supplementaries sign post crash *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.7.0] - 2025-01-11
### :sparkles: New Features
- [`35e8114`](https://github.com/SettingDust/lazyyyyy/commit/35e81141186d2a5e6e2ced7ec2ec0bd67205b349) - optimize forge DelegatingPackResources redundant list resources *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`c811838`](https://github.com/SettingDust/lazyyyyy/commit/c81183850864c72b0dbe40b86d372d5a8378a8fb) - **pack-resources-cache**: fix ignoring the last path segment *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.6.4] - 2025-01-09
### :bug: Bug Fixes
- [`760120b`](https://github.com/SettingDust/lazyyyyy/commit/760120bae7ff6ccc7a4ff162710a0db7ef09e4dd) - **pack-resources-cache**: builtin pack in mods aren't working *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.6.3] - 2025-01-09
### :bug: Bug Fixes
- [`cc6fc63`](https://github.com/SettingDust/lazyyyyy/commit/cc6fc63909624c9fd85a9f16c71c16aa8d7a2bfa) - make the renderers map mutable *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`4d23c62`](https://github.com/SettingDust/lazyyyyy/commit/4d23c62ce892fee04d623649586295c2efa0725b) - get rid of global coroutine scope *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.6.2] - 2025-01-07
### :bug: Bug Fixes
- [`db18586`](https://github.com/SettingDust/lazyyyyy/commit/db18586e09156f2a7a5ee24ac4d30036f3ccf73c) - **pack-resources-cache**: avoid crash when joining null paths *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.6.1] - 2025-01-07
### :bug: Bug Fixes
- [`796dc4e`](https://github.com/SettingDust/lazyyyyy/commit/796dc4ee42b322b68fc09ca8810d336c797a2e43) - crash causing by client mixins called on server side *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.6.0] - 2025-01-07
### :sparkles: New Features
- [`3396602`](https://github.com/SettingDust/lazyyyyy/commit/3396602be33e41287e795a7dbd46de8908b2cad3) - **lazy-entity-renderers**: supporting bovines-and-buttercups *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`841d785`](https://github.com/SettingDust/lazyyyyy/commit/841d7852cd67db7773a976cdb8554eb051f4cf37) - **pack-resources-cache**: error when loading cache causing stuck sometime *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`2f97e56`](https://github.com/SettingDust/lazyyyyy/commit/2f97e56f9ab2d54310bd5686d6e39afaee4e14b3) - **lazy-entity-renderers**: fix duplicating layers if mod iterate over all the renderers *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`bfe4396`](https://github.com/SettingDust/lazyyyyy/commit/bfe43967e2930b64d51ce999a3a5d124cf49edb9) - **lazy-entity-renderers**: allowing model depends on another in constructor by load the model if getting it *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`e4739b0`](https://github.com/SettingDust/lazyyyyy/commit/e4739b0b46d2be965e5a0f591f25e9f5af095687) - **lazy-entity-renderers**: split out the renderers to compat with mods iterate the renderers *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`616dba1`](https://github.com/SettingDust/lazyyyyy/commit/616dba1f8348b2f9349aaecc82e71f5caad2b8fa) - mixin config working with forge mixins *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.10] - 2025-01-01
### :bug: Bug Fixes
- [`8822068`](https://github.com/SettingDust/lazyyyyy/commit/8822068256617d0de2a34a24067ff0cb3096a997) - **pack-resources-cache**: race condition since kotlin `getOrPut` isn't working with concurrent *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`78f3398`](https://github.com/SettingDust/lazyyyyy/commit/78f3398873572cca2b1deae1ecadedc10863c566) - **pack-resources-cache**: cache the entries more concurrent *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`37a01da`](https://github.com/SettingDust/lazyyyyy/commit/37a01da6c1f66ed28e8631a4cd7e3a34f0fccfbc) - simply the concurrent exception fix *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.9] - 2024-12-31
### :bug: Bug Fixes
- [`b3af601`](https://github.com/SettingDust/lazyyyyy/commit/b3af601616806589d7b1fb235b8968853c6d2ffc) - try to fix ConcurrentModificationException again for lwjgl font *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.8] - 2024-12-31
### :sparkles: New Features
- [`29a60ad`](https://github.com/SettingDust/lazyyyyy/commit/29a60adac4a419f424d499126a267f75a7592798) - **faster-module**: try to implement with reflection *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`1704e79`](https://github.com/SettingDust/lazyyyyy/commit/1704e795a7c9f51d0cfb4f9e2af86d16d265f97c) - **faster-module**: inject the classes with instrumentation *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`ec8231a`](https://github.com/SettingDust/lazyyyyy/commit/ec8231af41874274e1b66c9aceaf04769f8c22cd) - **faster-mixin**: try to fix ConcurrentModificationException with async `DisplayWindow.start` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.7] - 2024-12-29
### :bug: Bug Fixes
- [`05645b5`](https://github.com/SettingDust/lazyyyyy/commit/05645b534b5d0819daa5ab8b41c216ca8722664b) - **faster-mixin**: try to fix concurrent exception with lwjgl *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.6] - 2024-12-29
### :bug: Bug Fixes
- [`dc973ee`](https://github.com/SettingDust/lazyyyyy/commit/dc973ee1984f2874daf2c467544fab4db34bda9a) - **faster-mixin**: working with mixin booster or connector *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.5] - 2024-12-29
### :bug: Bug Fixes
- [`3e036b0`](https://github.com/SettingDust/lazyyyyy/commit/3e036b0206cbc966c6139195c954ed3f108e9804) - **faster-mixin**: work without connector *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`c8117c0`](https://github.com/SettingDust/lazyyyyy/commit/c8117c0078f7a255701323a6c41d056325ce7004) - **faster-mixin**: faster pack cache & disable modernfix resourcepack perf *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0070b0b`](https://github.com/SettingDust/lazyyyyy/commit/0070b0b601a5f17b2f0c07755b4c5fda20c189f8) - **pack-resources-cache**: faster pack cache & disable modernfix resourcepack perf *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`69825fc`](https://github.com/SettingDust/lazyyyyy/commit/69825fca7fd4f090a293cc1395608ff383afd91e) - **deps**: bump org.gradle.toolchains.foojay-resolver-convention *(commit by [@dependabot[bot]](https://github.com/apps/dependabot))*


## [0.5.4] - 2024-12-04
### :sparkles: New Features
- [`f4cfecc`](https://github.com/SettingDust/lazyyyyy/commit/f4cfeccc388b1c07dbe66f4f0986f1ac7c6fcc50) - **lazy-entity-renderers**: compat with big brain *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`f79f4b1`](https://github.com/SettingDust/lazyyyyy/commit/f79f4b17079bb9e81590cf763872ce668d8c8230) - **lazy-entity-renderers**: missing remap on mixins *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`13000c6`](https://github.com/SettingDust/lazyyyyy/commit/13000c6654be32efdfc76bc4bf8197e3cda5ab66) - **async-model-baking**: assign location to the debug log *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`00a0d0e`](https://github.com/SettingDust/lazyyyyy/commit/00a0d0e2c743c2ba169bf16fe176c0709c79b694) - **pack-resources-cache**: remove directories without prefix *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.3] - 2024-12-03
### :bug: Bug Fixes
- [`49129d9`](https://github.com/SettingDust/lazyyyyy/commit/49129d99ff94e067e73e15ada17b39772fbed13c) - **lazy-entity-renderers**: the quark fix missin condition *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.2] - 2024-12-03
### :recycle: Refactors
- [`04219fe`](https://github.com/SettingDust/lazyyyyy/commit/04219fe5a5ac48751cd1b8aeaffbe556f4e5c0ea) - **pack-resources-cache**: move cache shared logic to new abstract class *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.1] - 2024-12-03
### :sparkles: New Features
- [`4d0a516`](https://github.com/SettingDust/lazyyyyy/commit/4d0a5166c5e981ca0f4165001f2a3dda2d48199c) - **pack-resources-cache**: add cache for vanilla pack resource *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`593472c`](https://github.com/SettingDust/lazyyyyy/commit/593472c07ea2cfb60c460e0a04cc2759f3623281) - runnable without ModernFix *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`25cedd1`](https://github.com/SettingDust/lazyyyyy/commit/25cedd150b38e682dccad08b787ce77ba44a76a5) - **pack-resources-cache**: respect the roots order for files *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`4c52270`](https://github.com/SettingDust/lazyyyyy/commit/4c522702547f29d27028257239a710f209b215e6) - **pack-resources-cache**: optimize the cache loader *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.5.0] - 2024-12-02
### :sparkles: New Features
- [`564811f`](https://github.com/SettingDust/lazyyyyy/commit/564811fd4ac9223a97fc9e7445912b1b39228eb6) - **pack-resources-cache**: add cache for file, folder and folder on forge *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`af5b176`](https://github.com/SettingDust/lazyyyyy/commit/af5b176f8635326edd9805bf302cb2e46a36cf09) - **lazy-entity-renderers**: don't add dummy renderer for normal entity *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`1347c9c`](https://github.com/SettingDust/lazyyyyy/commit/1347c9c2a9b96f2e7f04aba4aa34bd80d77306ef) - **yacl-lazy-animated-image**: load the image when render *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d61f1c8`](https://github.com/SettingDust/lazyyyyy/commit/d61f1c83dc5150d37690fd074d80013bc494a7ab) - **pack-resources-cache**: actually working on Forge and Connector *(commit by [@SettingDust](https://github.com/SettingDust))*

### :zap: Performance Improvements
- [`fbbfef1`](https://github.com/SettingDust/lazyyyyy/commit/fbbfef1118b1b30890e9f6fe8c55c7f666cab6ce) - **pack-resources-cache**: better performance for cache loader *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.4.0] - 2024-11-29
### :sparkles: New Features
- [`df78ca3`](https://github.com/SettingDust/lazyyyyy/commit/df78ca36a2b5a00c23c8150969151ef0689116d0) - avoid duplicates in moremcmeta sprites queue *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5fb5840`](https://github.com/SettingDust/lazyyyyy/commit/5fb58408f1f7b5d3975ed74fb7b2e9b17967dee3) - **toomanyplayers**: avoid requesting online whitelist in main thread *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5c604dc`](https://github.com/SettingDust/lazyyyyy/commit/5c604dc2f1d5bf4ce92731987caa8b49f16ce89e) - **axiom**: async init the jackson classes *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`dcb3765`](https://github.com/SettingDust/lazyyyyy/commit/dcb37651d33d7d1ab0f3252841b2c23272b5afb3) - lazy entity renderers working *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a446c19`](https://github.com/SettingDust/lazyyyyy/commit/a446c197ab0806ab79ed9dda59e75c2ae8ef0b6d) - add lazy block entity renderer *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0296292`](https://github.com/SettingDust/lazyyyyy/commit/0296292ebd9428906c1c9fbf5435d119e14b49a2) - add lazy player entity renderer *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a8375cb`](https://github.com/SettingDust/lazyyyyy/commit/a8375cb599419296e468255745c844e686c344cb) - async loading the renderers *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`0666658`](https://github.com/SettingDust/lazyyyyy/commit/066665800cc7b00e24e77bccd4ef43a4f0fdfc70) - **moremcmeta**: the mixin target is wrong *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`aff83f0`](https://github.com/SettingDust/lazyyyyy/commit/aff83f0b4dbd9aa2a086505d648858dec2638904) - post the player add layer event correctly *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.3.2] - 2024-11-27
### :bug: Bug Fixes
- [`5de07c2`](https://github.com/SettingDust/lazyyyyy/commit/5de07c20ffeb6475dbc71078baf944448ef9d186) - optional esf, etf *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.3.1] - 2024-11-24
### :bug: Bug Fixes
- [`2096d26`](https://github.com/SettingDust/lazyyyyy/commit/2096d26aa902de451a7b2e37a554845d2041365e) - **yacl**: avoid deadlock when loading *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.3.0] - 2024-11-24
### :sparkles: New Features
- [`fbd53aa`](https://github.com/SettingDust/lazyyyyy/commit/fbd53aae161dd5d016223e7faeb984ac5a4fba24) - create entity renderers in async *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`69dd578`](https://github.com/SettingDust/lazyyyyy/commit/69dd5783933bcd5773b29b4454fb067dc70fa67c) - add mixin config *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3637366`](https://github.com/SettingDust/lazyyyyy/commit/36373667268672e8a9b4e51489ea13c20a118695) - faster `prism` color loader *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d0669ca`](https://github.com/SettingDust/lazyyyyy/commit/d0669ca6848d0ae19207f594ce77c189db953b56) - async model baking *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`fb5b113`](https://github.com/SettingDust/lazyyyyy/commit/fb5b11378c475a1d8418a94f7628ba5cee926ba4) - **esf**: async sound event *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`b28572c`](https://github.com/SettingDust/lazyyyyy/commit/b28572ca8ff3e275a90e6232d72a77fccd12f194) - add ignore *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.2.0] - 2024-11-21
### :sparkles: New Features
- [`fa606f1`](https://github.com/SettingDust/lazyyyyy/commit/fa606f1c97e09181ba9ad698499950132487224b) - the hack working *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`642ece8`](https://github.com/SettingDust/lazyyyyy/commit/642ece8c0b14e11791fcfdeb79806c8fc020fa5a) - the faster mixin is working *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`58ed1bb`](https://github.com/SettingDust/lazyyyyy/commit/58ed1bb0d3da892f37dd344e503dc8ad706e1771) - use architectury *(commit by [@SettingDust](https://github.com/SettingDust))*


## [0.1.0] - 2024-11-17
### :sparkles: New Features
- [`3d0ddf2`](https://github.com/SettingDust/lazyyyyy/commit/3d0ddf2adddb0faa57b99301b6d7b8e689a5cb3d) - lazyyyyy yacl image loading *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`03652f5`](https://github.com/SettingDust/lazyyyyy/commit/03652f5815961074a5af5eb00001ef4df43b4f31) - yacl image loading lazyyyyy more *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`34fc2da`](https://github.com/SettingDust/lazyyyyy/commit/34fc2da631863181c3c80e558abc630ca453044f) - yacl image loading lazyyyyy from path and gif *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`9177763`](https://github.com/SettingDust/lazyyyyy/commit/91777634e88768e6df3b79258096c919a7aeaf06) - faster kiwi manifest finding *(commit by [@SettingDust](https://github.com/SettingDust))*

[0.1.0]: https://github.com/SettingDust/lazyyyyy/compare/0.0.0...0.1.0
[0.2.0]: https://github.com/SettingDust/lazyyyyy/compare/0.1.0...0.2.0
[0.3.0]: https://github.com/SettingDust/lazyyyyy/compare/0.2.0...0.3.0
[0.3.1]: https://github.com/SettingDust/lazyyyyy/compare/0.3.0...0.3.1
[0.3.2]: https://github.com/SettingDust/lazyyyyy/compare/0.3.1...0.3.2
[0.4.0]: https://github.com/SettingDust/lazyyyyy/compare/0.3.2...0.4.0
[0.5.0]: https://github.com/SettingDust/lazyyyyy/compare/0.4.1...0.5.0
[0.5.1]: https://github.com/SettingDust/lazyyyyy/compare/0.5.0...0.5.1
[0.5.2]: https://github.com/SettingDust/lazyyyyy/compare/0.5.1...0.5.2
[0.5.3]: https://github.com/SettingDust/lazyyyyy/compare/0.5.2...0.5.3
[0.5.4]: https://github.com/SettingDust/lazyyyyy/compare/0.5.3...0.5.4
[0.5.5]: https://github.com/SettingDust/lazyyyyy/compare/0.5.4...0.5.5
[0.5.6]: https://github.com/SettingDust/lazyyyyy/compare/0.5.5...0.5.6
[0.5.7]: https://github.com/SettingDust/lazyyyyy/compare/0.5.6...0.5.7
[0.5.8]: https://github.com/SettingDust/lazyyyyy/compare/0.5.7...0.5.8
[0.5.9]: https://github.com/SettingDust/lazyyyyy/compare/0.5.8...0.5.9
[0.5.10]: https://github.com/SettingDust/lazyyyyy/compare/0.5.9...0.5.10
[0.6.0]: https://github.com/SettingDust/lazyyyyy/compare/0.5.10...0.6.0
[0.6.1]: https://github.com/SettingDust/lazyyyyy/compare/0.6.0...0.6.1
[0.6.2]: https://github.com/SettingDust/lazyyyyy/compare/0.6.1...0.6.2
[0.6.3]: https://github.com/SettingDust/lazyyyyy/compare/0.6.2...0.6.3
[0.6.4]: https://github.com/SettingDust/lazyyyyy/compare/0.6.3...0.6.4
[0.7.0]: https://github.com/SettingDust/lazyyyyy/compare/0.6.4...0.7.0
[0.7.1]: https://github.com/SettingDust/lazyyyyy/compare/0.7.0...0.7.1
[0.7.2]: https://github.com/SettingDust/lazyyyyy/compare/0.7.1...0.7.2
[0.7.3]: https://github.com/SettingDust/lazyyyyy/compare/0.7.2...0.7.3
[0.7.4]: https://github.com/SettingDust/lazyyyyy/compare/0.7.3...0.7.4
[0.7.5]: https://github.com/SettingDust/lazyyyyy/compare/0.7.4...0.7.5
[0.7.6]: https://github.com/SettingDust/lazyyyyy/compare/0.7.5...0.7.6
[0.7.8]: https://github.com/SettingDust/lazyyyyy/compare/0.7.7...0.7.8
[0.7.9]: https://github.com/SettingDust/lazyyyyy/compare/0.7.8...0.7.9
[0.7.10]: https://github.com/SettingDust/lazyyyyy/compare/0.7.9...0.7.10
[0.7.11]: https://github.com/SettingDust/lazyyyyy/compare/0.7.10...0.7.11
[0.7.12]: https://github.com/SettingDust/lazyyyyy/compare/0.7.11...0.7.12
[0.7.13]: https://github.com/SettingDust/lazyyyyy/compare/0.7.12...0.7.13
[0.7.14]: https://github.com/SettingDust/lazyyyyy/compare/0.7.13...0.7.14
[0.8.0]: https://github.com/SettingDust/lazyyyyy/compare/0.7.14...0.8.0
[0.8.1]: https://github.com/SettingDust/lazyyyyy/compare/0.8.0...0.8.1
[0.8.2]: https://github.com/SettingDust/lazyyyyy/compare/0.8.1...0.8.2
[0.8.3]: https://github.com/SettingDust/lazyyyyy/compare/0.8.2...0.8.3
[0.8.4]: https://github.com/SettingDust/lazyyyyy/compare/0.8.3...0.8.4
[0.8.5]: https://github.com/SettingDust/lazyyyyy/compare/0.8.4...0.8.5
[0.8.6]: https://github.com/SettingDust/lazyyyyy/compare/0.8.5...0.8.6
[0.8.7]: https://github.com/SettingDust/lazyyyyy/compare/0.9.0...0.8.7
[0.8.8]: https://github.com/SettingDust/lazyyyyy/compare/0.8.7...0.8.8
[0.8.9]: https://github.com/SettingDust/lazyyyyy/compare/0.8.8...0.8.9
[0.8.10]: https://github.com/SettingDust/lazyyyyy/compare/0.8.9...0.8.10
[0.8.11]: https://github.com/SettingDust/lazyyyyy/compare/0.8.10...0.8.11
[0.8.12]: https://github.com/SettingDust/lazyyyyy/compare/0.8.11...0.8.12
[0.9.0]: https://github.com/SettingDust/lazyyyyy/compare/0.8.12...0.9.0
[0.10.0]: https://github.com/SettingDust/lazyyyyy/compare/0.9.0...0.10.0
[0.11.0]: https://github.com/SettingDust/lazyyyyy/compare/0.10.0...0.11.0
[0.11.1]: https://github.com/SettingDust/lazyyyyy/compare/0.11.0...0.11.1
[0.11.2]: https://github.com/SettingDust/lazyyyyy/compare/0.11.1...0.11.2
[0.12.0]: https://github.com/SettingDust/lazyyyyy/compare/0.11.2...0.12.0
[0.13.0]: https://github.com/SettingDust/lazyyyyy/compare/0.12.0...0.13.0
[0.13.1]: https://github.com/SettingDust/lazyyyyy/compare/0.13.0...0.13.1
[0.13.2]: https://github.com/SettingDust/lazyyyyy/compare/0.13.1...0.13.2
[0.14.0]: https://github.com/SettingDust/lazyyyyy/compare/0.13.2...0.14.0
[0.14.1]: https://github.com/SettingDust/lazyyyyy/compare/0.14.0...0.14.1
[0.14.2]: https://github.com/SettingDust/lazyyyyy/compare/0.14.1...0.14.2
[0.14.3]: https://github.com/SettingDust/lazyyyyy/compare/0.14.2...0.14.3
[0.14.4]: https://github.com/SettingDust/lazyyyyy/compare/0.14.3...0.14.4
[0.14.5]: https://github.com/SettingDust/lazyyyyy/compare/0.14.4...0.14.5
[0.14.6]: https://github.com/SettingDust/lazyyyyy/compare/0.14.5...0.14.6
[0.14.7]: https://github.com/SettingDust/lazyyyyy/compare/0.14.6...0.14.7
[0.14.8]: https://github.com/SettingDust/lazyyyyy/compare/0.14.7...0.14.8
[0.14.9]: https://github.com/SettingDust/lazyyyyy/compare/0.14.8...0.14.9
[0.14.10]: https://github.com/SettingDust/lazyyyyy/compare/0.14.9...0.14.10
[0.14.11]: https://github.com/SettingDust/lazyyyyy/compare/0.14.10...0.14.11
[0.14.12]: https://github.com/SettingDust/lazyyyyy/compare/0.14.11...0.14.12
[0.14.13]: https://github.com/SettingDust/lazyyyyy/compare/0.14.12...0.14.13
[0.14.14]: https://github.com/SettingDust/lazyyyyy/compare/0.14.13...0.14.14
[0.14.15]: https://github.com/SettingDust/lazyyyyy/compare/0.14.14...0.14.15
[0.14.16]: https://github.com/SettingDust/lazyyyyy/compare/0.14.15...0.14.16
[0.14.17]: https://github.com/SettingDust/lazyyyyy/compare/0.14.16...0.14.17
[0.14.18]: https://github.com/SettingDust/lazyyyyy/compare/0.14.17...0.14.18
[0.14.19]: https://github.com/SettingDust/lazyyyyy/compare/0.14.18...0.14.19
[0.15.0]: https://github.com/SettingDust/lazyyyyy/compare/0.14.19...0.15.0
[0.16.0]: https://github.com/SettingDust/lazyyyyy/compare/0.15.0...0.16.0
[0.16.1]: https://github.com/SettingDust/lazyyyyy/compare/0.16.0...0.16.1
[0.16.2]: https://github.com/SettingDust/lazyyyyy/compare/0.16.1...0.16.2
[0.16.3]: https://github.com/SettingDust/lazyyyyy/compare/0.16.2...0.16.3
[0.16.4]: https://github.com/SettingDust/lazyyyyy/compare/0.16.3...0.16.4
[0.16.5]: https://github.com/SettingDust/lazyyyyy/compare/0.16.4...0.16.5
[0.16.6]: https://github.com/SettingDust/lazyyyyy/compare/0.16.5...0.16.6
[0.16.7]: https://github.com/SettingDust/lazyyyyy/compare/0.16.6...0.16.7
[0.16.8]: https://github.com/SettingDust/lazyyyyy/compare/0.16.7...0.16.8
