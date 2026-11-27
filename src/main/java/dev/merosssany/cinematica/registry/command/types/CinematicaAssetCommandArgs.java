package dev.merosssany.cinematica.registry.command.types;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.merosssany.cinematica.core.data.CinematicaAsset;
import dev.merosssany.cinematica.core.data.loader.CinematicaAssetLoader;
import dev.merosssany.cinematica.core.data.loader.CinematicaProjectLoader;

import java.util.concurrent.CompletableFuture;

public class CinematicaAssetCommandArgs<T extends CinematicaAsset> implements ArgumentType<T> {
    private final Class<? extends CinematicaAssetLoader<T>> loader;
    
    protected CinematicaAssetCommandArgs(Class<? extends CinematicaAssetLoader<T>> loader) {
        this.loader = loader;
    }
    
    @Override
    public T parse(StringReader reader) throws CommandSyntaxException {
        T result = CinematicaProjectLoader.get(reader.readQuotedString(), this.loader);
        if (result != null) {
            return result;
        } else throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        for (String slideshow : CinematicaProjectLoader.getLoader(loader).getRegistered()) {
            builder.suggest("\""+slideshow+"\"");
        }
        return builder.buildFuture();
    }
}
