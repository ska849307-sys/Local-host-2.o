.class public final Lcom/example/MainActivity;
.super Landroidx/activity/ComponentActivity;
.source "MainActivity.kt"


# annotations
.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nMainActivity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MainActivity.kt\ncom/example/MainActivity\n+ 2 ActivityViewModelLazy.kt\nandroidx/activity/ActivityViewModelLazyKt\n+ 3 ImageLoader.kt\ncoil/ImageLoader$Builder\n+ 4 ComponentRegistry.kt\ncoil/ComponentRegistry$Builder\n*L\n1#1,937:1\n70#2,11:938\n192#3:949\n154#4:950\n*S KotlinDebug\n*F\n+ 1 MainActivity.kt\ncom/example/MainActivity\n*L\n121#1:938,11\n139#1:949\n140#1:950\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0008\u0007\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\u0008\u0002\u0010\u0003J\u0012\u0010\n\u001a\u00020\u000b2\u0008\u0010\u000c\u001a\u0004\u0018\u00010\rH\u0014R\u001b\u0010\u0004\u001a\u00020\u00058BX\u0082\u0084\u0002\u00a2\u0006\u000c\n\u0004\u0008\u0008\u0010\t\u001a\u0004\u0008\u0006\u0010\u0007\u00a8\u0006\u000e"
    }
    d2 = {
        "Lcom/example/MainActivity;",
        "Landroidx/activity/ComponentActivity;",
        "<init>",
        "()V",
        "viewModel",
        "Lcom/example/localcast/viewmodel/LocalCastViewModel;",
        "getViewModel",
        "()Lcom/example/localcast/viewmodel/LocalCastViewModel;",
        "viewModel$delegate",
        "Lkotlin/Lazy;",
        "onCreate",
        "",
        "savedInstanceState",
        "Landroid/os/Bundle;",
        "app"
    }
    k = 0x1
    mv = {
        0x2,
        0x2,
        0x0
    }
    xi = 0x30
.end annotation


# static fields
.field public static final $stable:I


# instance fields
.field private final viewModel$delegate:Lkotlin/Lazy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    const/16 v0, 0x8

    sput v0, Lcom/example/MainActivity;->$stable:I

    return-void
.end method

.method public constructor <init>()V
    .locals 9

    .line 119
    invoke-direct {p0}, Landroidx/activity/ComponentActivity;-><init>()V

    .line 121
    move-object v0, p0

    check-cast v0, Landroidx/activity/ComponentActivity;

    .line 938
    .local v0, "$this$viewModels_u24default\\1":Landroidx/activity/ComponentActivity;
    nop

    .line 939
    const/4 v1, 0x0

    .line 938
    .local v1, "extrasProducer\\1":Lkotlin/jvm/functions/Function0;
    nop

    .line 940
    const/4 v2, 0x0

    .line 938
    .local v2, "factoryProducer\\1":Lkotlin/jvm/functions/Function0;
    const/4 v3, 0x0

    .line 942
    .local v3, "$i$f$viewModels\\1\\121":I
    new-instance v4, Lcom/example/MainActivity$special$$inlined$viewModels$default$1;

    invoke-direct {v4, v0}, Lcom/example/MainActivity$special$$inlined$viewModels$default$1;-><init>(Landroidx/activity/ComponentActivity;)V

    check-cast v4, Lkotlin/jvm/functions/Function0;

    .line 944
    .local v4, "factoryPromise\\1":Lkotlin/jvm/functions/Function0;
    new-instance v5, Landroidx/lifecycle/ViewModelLazy;

    const-class v6, Lcom/example/localcast/viewmodel/LocalCastViewModel;

    invoke-static {v6}, Lkotlin/jvm/internal/Reflection;->getOrCreateKotlinClass(Ljava/lang/Class;)Lkotlin/reflect/KClass;

    move-result-object v6

    .line 946
    new-instance v7, Lcom/example/MainActivity$special$$inlined$viewModels$default$2;

    invoke-direct {v7, v0}, Lcom/example/MainActivity$special$$inlined$viewModels$default$2;-><init>(Landroidx/activity/ComponentActivity;)V

    check-cast v7, Lkotlin/jvm/functions/Function0;

    .line 947
    nop

    .line 948
    new-instance v8, Lcom/example/MainActivity$special$$inlined$viewModels$default$3;

    invoke-direct {v8, v1, v0}, Lcom/example/MainActivity$special$$inlined$viewModels$default$3;-><init>(Lkotlin/jvm/functions/Function0;Landroidx/activity/ComponentActivity;)V

    check-cast v8, Lkotlin/jvm/functions/Function0;

    .line 944
    invoke-direct {v5, v6, v7, v4, v8}, Landroidx/lifecycle/ViewModelLazy;-><init>(Lkotlin/reflect/KClass;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)V

    check-cast v5, Lkotlin/Lazy;

    .line 121
    .end local v0    # "$this$viewModels_u24default\\1":Landroidx/activity/ComponentActivity;
    .end local v1    # "extrasProducer\\1":Lkotlin/jvm/functions/Function0;
    .end local v2    # "factoryProducer\\1":Lkotlin/jvm/functions/Function0;
    .end local v3    # "$i$f$viewModels\\1\\121":I
    .end local v4    # "factoryPromise\\1":Lkotlin/jvm/functions/Function0;
    iput-object v5, p0, Lcom/example/MainActivity;->viewModel$delegate:Lkotlin/Lazy;

    .line 119
    return-void
.end method

.method private final getViewModel()Lcom/example/localcast/viewmodel/LocalCastViewModel;
    .locals 1

    .line 121
    iget-object v0, p0, Lcom/example/MainActivity;->viewModel$delegate:Lkotlin/Lazy;

    invoke-interface {v0}, Lkotlin/Lazy;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;

    return-object v0
.end method

.method static final onCreate$lambda$1(Lcom/example/MainActivity;)Lcoil/ImageLoader;
    .locals 9
    .param p0, "this$0"    # Lcom/example/MainActivity;

    .line 138
    new-instance v0, Lcoil/ImageLoader$Builder;

    invoke-virtual {p0}, Lcom/example/MainActivity;->getApplicationContext()Landroid/content/Context;

    move-result-object v1

    const-string v2, "getApplicationContext(...)"

    invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {v0, v1}, Lcoil/ImageLoader$Builder;-><init>(Landroid/content/Context;)V

    .line 139
    nop

    .local v0, "this_\\1":Lcoil/ImageLoader$Builder;
    const/4 v1, 0x0

    .line 949
    .local v1, "$i$f$components\\1\\139":I
    new-instance v3, Lcoil/ComponentRegistry$Builder;

    invoke-direct {v3}, Lcoil/ComponentRegistry$Builder;-><init>()V

    move-object v4, v3

    .local v4, "$this$onCreate_u24lambda_u241_u24lambda_u240\\2":Lcoil/ComponentRegistry$Builder;
    const/4 v5, 0x0

    .line 140
    .local v5, "$i$a$-components-MainActivity$onCreate$1$1\\2\\949\\0":I
    new-instance v6, Lcom/example/localcast/util/VideoFrameFetcher$Factory;

    invoke-virtual {p0}, Lcom/example/MainActivity;->getApplicationContext()Landroid/content/Context;

    move-result-object v7

    invoke-static {v7, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {v6, v7}, Lcom/example/localcast/util/VideoFrameFetcher$Factory;-><init>(Landroid/content/Context;)V

    move-object v2, v6

    check-cast v2, Lcoil/fetch/Fetcher$Factory;

    .local v2, "factory\\3":Lcoil/fetch/Fetcher$Factory;
    move-object v6, v4

    .local v6, "this_\\3":Lcoil/ComponentRegistry$Builder;
    const/4 v7, 0x0

    .line 950
    .local v7, "$i$f$add\\3\\140":I
    const-class v8, Landroid/net/Uri;

    invoke-virtual {v6, v2, v8}, Lcoil/ComponentRegistry$Builder;->add(Lcoil/fetch/Fetcher$Factory;Ljava/lang/Class;)Lcoil/ComponentRegistry$Builder;

    .line 141
    .end local v2    # "factory\\3":Lcoil/fetch/Fetcher$Factory;
    .end local v6    # "this_\\3":Lcoil/ComponentRegistry$Builder;
    .end local v7    # "$i$f$add\\3\\140":I
    nop

    .line 949
    .end local v4    # "$this$onCreate_u24lambda_u241_u24lambda_u240\\2":Lcoil/ComponentRegistry$Builder;
    .end local v5    # "$i$a$-components-MainActivity$onCreate$1$1\\2\\949\\0":I
    invoke-virtual {v3}, Lcoil/ComponentRegistry$Builder;->build()Lcoil/ComponentRegistry;

    move-result-object v2

    invoke-virtual {v0, v2}, Lcoil/ImageLoader$Builder;->components(Lcoil/ComponentRegistry;)Lcoil/ImageLoader$Builder;

    move-result-object v0

    .line 142
    .end local v0    # "this_\\1":Lcoil/ImageLoader$Builder;
    .end local v1    # "$i$f$components\\1\\139":I
    const/4 v1, 0x1

    invoke-virtual {v0, v1}, Lcoil/ImageLoader$Builder;->crossfade(Z)Lcoil/ImageLoader$Builder;

    move-result-object v0

    .line 143
    invoke-virtual {v0}, Lcoil/ImageLoader$Builder;->build()Lcoil/ImageLoader;

    move-result-object v0

    return-object v0
.end method

.method static final onCreate$lambda$3(Lcom/example/MainActivity;ZLandroidx/compose/runtime/Composer;I)Lkotlin/Unit;
    .locals 7
    .param p0, "this$0"    # Lcom/example/MainActivity;
    .param p1, "$isTv"    # Z
    .param p2, "$composer"    # Landroidx/compose/runtime/Composer;
    .param p3, "$changed"    # I

    const-string v0, "C146@6843L86,146@6806L123:MainActivity.kt#to5c3"

    invoke-static {p2, v0}, Landroidx/compose/runtime/ComposerKt;->sourceInformation(Landroidx/compose/runtime/Composer;Ljava/lang/String;)V

    and-int/lit8 v0, p3, 0x3

    const/4 v1, 0x2

    if-ne v0, v1, :cond_1

    invoke-interface {p2}, Landroidx/compose/runtime/Composer;->getSkipping()Z

    move-result v0

    if-nez v0, :cond_0

    goto :goto_0

    .line 146
    :cond_0
    invoke-interface {p2}, Landroidx/compose/runtime/Composer;->skipToGroupEnd()V

    move-object v4, p2

    goto :goto_1

    .line 0
    :cond_1
    :goto_0
    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->isTraceInProgress()Z

    move-result v0

    if-eqz v0, :cond_2

    const/4 v0, -0x1

    const-string v1, "com.example.MainActivity.onCreate.<anonymous> (MainActivity.kt:146)"

    const v2, -0x23d4bb05

    invoke-static {v2, p3, v0, v1}, Landroidx/compose/runtime/ComposerKt;->traceEventStart(IIILjava/lang/String;)V

    .line 147
    :cond_2
    new-instance v0, Lcom/example/MainActivity$$ExternalSyntheticLambda2;

    invoke-direct {v0, p0, p1}, Lcom/example/MainActivity$$ExternalSyntheticLambda2;-><init>(Lcom/example/MainActivity;Z)V

    const/16 v1, 0x36

    const v2, 0x19ea12c7

    const/4 v3, 0x1

    invoke-static {v2, v3, v0, p2, v1}, Landroidx/compose/runtime/internal/ComposableLambdaKt;->rememberComposableLambda(IZLjava/lang/Object;Landroidx/compose/runtime/Composer;I)Landroidx/compose/runtime/internal/ComposableLambda;

    move-result-object v0

    move-object v3, v0

    check-cast v3, Lkotlin/jvm/functions/Function2;

    const/16 v5, 0x186

    const/4 v6, 0x2

    const/4 v1, 0x1

    const/4 v2, 0x0

    move-object v4, p2

    .end local p2    # "$composer":Landroidx/compose/runtime/Composer;
    .local v4, "$composer":Landroidx/compose/runtime/Composer;
    invoke-static/range {v1 .. v6}, Lcom/example/ui/theme/ThemeKt;->MyApplicationTheme(ZZLkotlin/jvm/functions/Function2;Landroidx/compose/runtime/Composer;II)V

    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->isTraceInProgress()Z

    move-result p2

    if-eqz p2, :cond_3

    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->traceEventEnd()V

    .line 150
    :cond_3
    :goto_1
    sget-object p2, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p2
.end method

.method static final onCreate$lambda$3$lambda$2(Lcom/example/MainActivity;ZLandroidx/compose/runtime/Composer;I)Lkotlin/Unit;
    .locals 4
    .param p0, "this$0"    # Lcom/example/MainActivity;
    .param p1, "$isTv"    # Z
    .param p2, "$composer"    # Landroidx/compose/runtime/Composer;
    .param p3, "$changed"    # I

    const-string v0, "C147@6861L54:MainActivity.kt#to5c3"

    invoke-static {p2, v0}, Landroidx/compose/runtime/ComposerKt;->sourceInformation(Landroidx/compose/runtime/Composer;Ljava/lang/String;)V

    and-int/lit8 v0, p3, 0x3

    const/4 v1, 0x2

    if-ne v0, v1, :cond_1

    invoke-interface {p2}, Landroidx/compose/runtime/Composer;->getSkipping()Z

    move-result v0

    if-nez v0, :cond_0

    goto :goto_0

    .line 147
    :cond_0
    invoke-interface {p2}, Landroidx/compose/runtime/Composer;->skipToGroupEnd()V

    goto :goto_1

    .line 0
    :cond_1
    :goto_0
    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->isTraceInProgress()Z

    move-result v0

    if-eqz v0, :cond_2

    const/4 v0, -0x1

    const-string v1, "com.example.MainActivity.onCreate.<anonymous>.<anonymous> (MainActivity.kt:147)"

    const v2, 0x19ea12c7

    invoke-static {v2, p3, v0, v1}, Landroidx/compose/runtime/ComposerKt;->traceEventStart(IIILjava/lang/String;)V

    .line 148
    :cond_2
    :try_start_0
    invoke-direct {p0}, Lcom/example/MainActivity;->getViewModel()Lcom/example/localcast/viewmodel/LocalCastViewModel;

    move-result-object v0

    const/4 v1, 0x0

    invoke-static {v0, p1, p2, v1, v1}, Lcom/example/MainActivityKt;->LocalCastApp(Lcom/example/localcast/viewmodel/LocalCastViewModel;ZLandroidx/compose/runtime/Composer;II)V
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_trace

    :catch_0
    move-exception v0

    const-string v1, "MainActivity"

    const-string v2, "Compose render fallback"

    invoke-static {v1, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    :goto_trace
    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->isTraceInProgress()Z

    move-result v0

    if-eqz v0, :cond_3

    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->traceEventEnd()V

    .line 149
    :cond_3
    :goto_1
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method


# virtual methods
.method protected onCreate(Landroid/os/Bundle;)V
    .locals 7
    .param p1, "savedInstanceState"    # Landroid/os/Bundle;

    .line 124
    invoke-super {p0, p1}, Landroidx/activity/ComponentActivity;->onCreate(Landroid/os/Bundle;)V

    :try_start_0
    new-instance v0, Lcom/example/SafeCrashHandler;

    invoke-direct {v0}, Lcom/example/SafeCrashHandler;-><init>()V

    invoke-static {v0}, Ljava/lang/Thread;->setDefaultUncaughtExceptionHandler(Ljava/lang/Thread$UncaughtExceptionHandler;)V
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    .line 125
    :goto_0
    move-object v0, p0

    check-cast v0, Landroidx/activity/ComponentActivity;

    const/4 v1, 0x3

    const/4 v2, 0x0

    :try_start_1
    invoke-static {v0, v2, v2, v1, v2}, Landroidx/activity/EdgeToEdge;->enable$default(Landroidx/activity/ComponentActivity;Landroidx/activity/SystemBarStyle;Landroidx/activity/SystemBarStyle;ILjava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/Throwable; {:try_start_1 .. :try_end_1} :catch_1

    goto :goto_1

    :catch_1
    move-exception v0

    :goto_1
    nop

    .line 128
    const-string v0, "uimode"

    invoke-virtual {p0, v0}, Lcom/example/MainActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    instance-of v1, v0, Landroid/app/UiModeManager;

    if-eqz v1, :cond_0

    check-cast v0, Landroid/app/UiModeManager;

    goto :goto_2

    :cond_0
    move-object v0, v2

    .line 129
    .local v0, "uiModeManager":Landroid/app/UiModeManager;
    :goto_2
    const/4 v1, 0x0

    const/4 v3, 0x1

    if-eqz v0, :cond_1

    invoke-virtual {v0}, Landroid/app/UiModeManager;->getCurrentModeType()I

    move-result v4

    const/4 v5, 0x4

    if-ne v4, v5, :cond_1

    move v4, v3

    goto :goto_3

    :cond_1
    move v4, v1

    :goto_3
    if-nez v4, :cond_2

    .line 130
    invoke-virtual {p0}, Lcom/example/MainActivity;->getPackageManager()Landroid/content/pm/PackageManager;

    move-result-object v4

    const-string v5, "android.software.leanback"

    invoke-virtual {v4, v5}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    move-result v4

    if-nez v4, :cond_2

    .line 131
    invoke-virtual {p0}, Lcom/example/MainActivity;->getPackageManager()Landroid/content/pm/PackageManager;

    move-result-object v4

    const-string v5, "android.hardware.type.television"

    invoke-virtual {v4, v5}, Landroid/content/pm/PackageManager;->hasSystemFeature(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_3

    :cond_2
    move v1, v3

    .line 129
    :cond_3
    nop

    .line 132
    .local v1, "isTv":Z
    :try_start_2
    invoke-direct {p0}, Lcom/example/MainActivity;->getViewModel()Lcom/example/localcast/viewmodel/LocalCastViewModel;

    move-result-object v4

    if-eqz v1, :cond_4

    .line 133
    sget-object v5, Lcom/example/localcast/model/AppMode;->TV_RECEIVER:Lcom/example/localcast/model/AppMode;

    invoke-virtual {v4, v5}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->setAppMode(Lcom/example/localcast/model/AppMode;)V
    :try_end_2
    .catch Ljava/lang/Throwable; {:try_start_2 .. :try_end_2} :catch_2

    :cond_4
    goto :goto_4

    :catch_2
    move-exception v4

    const-string v5, "MainActivity"

    const-string v6, "Safe catch: initial mode setup error"

    invoke-static {v5, v6, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 137
    :goto_4
    :try_start_3
    new-instance v4, Lcom/example/MainActivity$$ExternalSyntheticLambda0;

    invoke-direct {v4, p0}, Lcom/example/MainActivity$$ExternalSyntheticLambda0;-><init>(Lcom/example/MainActivity;)V

    invoke-static {v4}, Lcoil/Coil;->setImageLoader(Lcoil/ImageLoaderFactory;)V
    :try_end_3
    .catch Ljava/lang/Throwable; {:try_start_3 .. :try_end_3} :catch_3

    goto :goto_5

    :catch_3
    move-exception v4

    :goto_5
    nop

    .line 146
    move-object v4, p0

    check-cast v4, Landroidx/activity/ComponentActivity;

    new-instance v5, Lcom/example/MainActivity$$ExternalSyntheticLambda1;

    invoke-direct {v5, p0, v1}, Lcom/example/MainActivity$$ExternalSyntheticLambda1;-><init>(Lcom/example/MainActivity;Z)V

    const v6, -0x23d4bb05

    invoke-static {v6, v3, v5}, Landroidx/compose/runtime/internal/ComposableLambdaKt;->composableLambdaInstance(IZLjava/lang/Object;)Landroidx/compose/runtime/internal/ComposableLambda;

    move-result-object v5

    check-cast v5, Lkotlin/jvm/functions/Function2;

    :try_start_4
    invoke-static {v4, v2, v5, v3, v2}, Landroidx/activity/compose/ComponentActivityKt;->setContent$default(Landroidx/activity/ComponentActivity;Landroidx/compose/runtime/CompositionContext;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)V
    :try_end_4
    .catch Ljava/lang/Throwable; {:try_start_4 .. :try_end_4} :catch_4

    goto :goto_6

    :catch_4
    move-exception v4

    const-string v5, "MainActivity"

    const-string v6, "Safe catch: setContent failed"

    invoke-static {v5, v6, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    :try_start_5
    new-instance v0, Landroid/widget/FrameLayout;

    invoke-direct {v0, p0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    invoke-virtual {p0, v0}, Lcom/example/MainActivity;->setContentView(Landroid/view/View;)V
    :try_end_5
    .catch Ljava/lang/Throwable; {:try_start_5 .. :try_end_5} :catch_5

    :catch_5
    :goto_6
    nop

    .line 151
    return-void
.end method
