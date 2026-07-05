package client;

import client.ui.ScreenManager;
import com.google.inject.Binder;
import com.google.inject.Module;
import com.google.inject.Scopes;
import client.api.ServerApi;
import client.config.Config;
import client.scenes.AddQuoteCtrl;
import client.scenes.MainCtrl;
import client.scenes.QuoteOverviewCtrl;
import client.scenes.RecipeDetailController;


public class MyModule implements Module {

    @Override
    public void configure(Binder binder) {
        binder.bind(MainCtrl.class).in(Scopes.SINGLETON);
        binder.bind(ScreenManager.class).in(Scopes.SINGLETON);
        binder.bind(AddQuoteCtrl.class).in(Scopes.SINGLETON);
        binder.bind(QuoteOverviewCtrl.class).in(Scopes.SINGLETON);
        // provide one shared Config loaded from disk
        binder.bind(Config.class).toInstance(Config.load());
        //ServerApi should be injectable
        binder.bind(ServerApi.class).in(Scopes.SINGLETON);
        binder.bind(RecipeDetailController.class).in(Scopes.SINGLETON);
    }
}