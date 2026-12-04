# The widget provider and the tile are named in the manifest, so they must survive shrinking.
-keep class in.nijatva.unisearch.SearchWidget { *; }
-keep class in.nijatva.unisearch.service.TileService { *; }
-keep class in.nijatva.unisearch.App { *; }
