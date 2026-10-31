.class public final Lcom/example/localcast/ui/common/DeviceSetupScreenKt;
.super Ljava/lang/Object;
.source "DeviceSetupScreen.kt"


# annotations
.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nDeviceSetupScreen.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DeviceSetupScreen.kt\ncom/example/localcast/ui/common/DeviceSetupScreenKt\n+ 2 Composer.kt\nandroidx/compose/runtime/ComposerKt\n+ 3 Box.kt\nandroidx/compose/foundation/layout/BoxKt\n+ 4 Layout.kt\nandroidx/compose/ui/layout/LayoutKt\n+ 5 Composables.kt\nandroidx/compose/runtime/ComposablesKt\n+ 6 Composer.kt\nandroidx/compose/runtime/Updater\n+ 7 Dp.kt\nandroidx/compose/ui/unit/DpKt\n+ 8 Column.kt\nandroidx/compose/foundation/layout/ColumnKt\n+ 9 Row.kt\nandroidx/compose/foundation/layout/RowKt\n+ 10 SnapshotState.kt\nandroidx/compose/runtime/SnapshotStateKt__SnapshotStateKt\n*L\n1#1,238:1\n1225#2,6:239\n1225#2,6:245\n1225#2,6:332\n71#3:251\n69#3,5:252\n74#3:285\n78#3:331\n71#3:342\n69#3,5:343\n74#3:376\n78#3:422\n78#4,6:257\n85#4,4:272\n89#4,2:282\n78#4,6:291\n85#4,4:306\n89#4,2:316\n93#4:326\n93#4:330\n78#4,6:348\n85#4,4:363\n89#4,2:373\n78#4,6:385\n85#4,4:400\n89#4,2:410\n93#4:417\n93#4:421\n368#5,9:263\n377#5:284\n368#5,9:297\n377#5:318\n378#5,2:324\n378#5,2:328\n368#5,9:354\n377#5:375\n368#5,9:391\n377#5:412\n378#5,2:415\n378#5,2:419\n4032#6,6:276\n4032#6,6:310\n4032#6,6:367\n4032#6,6:404\n148#7:286\n148#7:287\n148#7:320\n148#7:321\n148#7:322\n148#7:323\n148#7:338\n148#7:339\n148#7:340\n148#7:341\n148#7:414\n85#8,3:288\n88#8:319\n92#8:327\n98#9:377\n94#9,7:378\n101#9:413\n105#9:418\n81#10:423\n81#10:424\n81#10:425\n81#10:426\n*S KotlinDebug\n*F\n+ 1 DeviceSetupScreen.kt\ncom/example/localcast/ui/common/DeviceSetupScreenKt\n*L\n66#1:239,6\n68#1:245,6\n173#1:332,6\n72#1:251\n72#1:252,5\n72#1:285\n72#1:331\n213#1:342\n213#1:343,5\n213#1:376\n213#1:422\n72#1:257,6\n72#1:272,4\n72#1:282,2\n87#1:291,6\n87#1:306,4\n87#1:316,2\n87#1:326\n72#1:330\n213#1:348,6\n213#1:363,4\n213#1:373,2\n217#1:385,6\n217#1:400,4\n217#1:410,2\n217#1:417\n213#1:421\n72#1:263,9\n72#1:284\n87#1:297,9\n87#1:318\n87#1:324,2\n72#1:328,2\n213#1:354,9\n213#1:375\n217#1:391,9\n217#1:412\n217#1:415,2\n213#1:419,2\n72#1:276,6\n87#1:310,6\n213#1:367,6\n217#1:404,6\n89#1:286\n92#1:287\n110#1:320\n123#1:321\n136#1:322\n158#1:323\n193#1:338\n196#1:339\n198#1:340\n207#1:341\n225#1:414\n87#1:288,3\n87#1:319\n87#1:327\n217#1:377\n217#1:378,7\n217#1:413\n217#1:418\n174#1:423\n176#1:424\n181#1:425\n186#1:426\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000:\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0010\u000e\n\u0002\u0008\u0004\n\u0002\u0018\u0002\n\u0002\u0008\u0004\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0000\u001a=\u0010\u0000\u001a\u00020\u00012\u000c\u0010\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00010\u00032\u000c\u0010\u0004\u001a\u0008\u0012\u0004\u0012\u00020\u00010\u00032\u0008\u0008\u0002\u0010\u0005\u001a\u00020\u00062\u0008\u0008\u0002\u0010\u0007\u001a\u00020\u0008H\u0007\u00a2\u0006\u0002\u0010\t\u001aI\u0010\n\u001a\u00020\u00012\u0006\u0010\u000b\u001a\u00020\u000c2\u0006\u0010\r\u001a\u00020\u000c2\u000c\u0010\u000e\u001a\u0008\u0012\u0004\u0012\u00020\u00010\u00032\u0006\u0010\u000f\u001a\u00020\u000c2\u0008\u0008\u0002\u0010\u0007\u001a\u00020\u00082\n\u0008\u0002\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0003\u00a2\u0006\u0002\u0010\u0012\u00a8\u0006\u0013\u00b2\u0006\n\u0010\u0014\u001a\u00020\u0006X\u008a\u0084\u0002\u00b2\u0006\n\u0010\u0015\u001a\u00020\u0016X\u008a\u0084\u0002\u00b2\u0006\n\u0010\u0017\u001a\u00020\u0018X\u008a\u0084\u0002\u00b2\u0006\n\u0010\u0019\u001a\u00020\u0018X\u008a\u0084\u0002"
    }
    d2 = {
        "DeviceSetupScreen",
        "",
        "onSelectPhone",
        "Lkotlin/Function0;",
        "onSelectTv",
        "overscan",
        "",
        "modifier",
        "Landroidx/compose/ui/Modifier;",
        "(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;ZLandroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;II)V",
        "DeviceSelectionButton",
        "iconEmoji",
        "",
        "label",
        "onClick",
        "testTag",
        "focusRequester",
        "Landroidx/compose/ui/focus/FocusRequester;",
        "(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Ljava/lang/String;Landroidx/compose/ui/Modifier;Landroidx/compose/ui/focus/FocusRequester;Landroidx/compose/runtime/Composer;II)V",
        "app",
        "isFocused",
        "scale",
        "",
        "containerColor",
        "Landroidx/compose/ui/graphics/Color;",
        "borderColor"
    }
    k = 0x2
    mv = {
        0x2,
        0x2,
        0x0
    }
    xi = 0x30
.end annotation


# direct methods
.method private static final DeviceSelectionButton(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Ljava/lang/String;Landroidx/compose/ui/Modifier;Landroidx/compose/ui/focus/FocusRequester;Landroidx/compose/runtime/Composer;II)V
    .locals 112
    .param p0, "iconEmoji"    # Ljava/lang/String;
    .param p1, "label"    # Ljava/lang/String;
    .param p2, "onClick"    # Lkotlin/jvm/functions/Function0;
    .param p3, "testTag"    # Ljava/lang/String;
    .param p4, "modifier"    # Landroidx/compose/ui/Modifier;
    .param p5, "focusRequester"    # Landroidx/compose/ui/focus/FocusRequester;
    .param p6, "$composer"    # Landroidx/compose/runtime/Composer;
    .param p7, "$changed"    # I
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            "Ljava/lang/String;",
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;",
            "Ljava/lang/String;",
            "Landroidx/compose/ui/Modifier;",
            "Landroidx/compose/ui/focus/FocusRequester;",
            "Landroidx/compose/runtime/Composer;",
            "II)V"
        }
    .end annotation

    .line 172
    move-object/from16 v4, p3

    move/from16 v7, p7

    const v0, -0x6dff74d

    move-object/from16 v1, p6

    invoke-interface {v1, v0}, Landroidx/compose/runtime/Composer;->startRestartGroup(I)Landroidx/compose/runtime/Composer;

    move-result-object v13

    .end local p6    # "$composer":Landroidx/compose/runtime/Composer;
    .local v13, "$composer":Landroidx/compose/runtime/Composer;
    const-string v1, "C(DeviceSelectionButton)P(1,2,4,5,3)172@6173L39,173@6252L25,175@6296L107,180@6431L132,185@6588L126,212@7448L710:DeviceSetupScreen.kt#u0yh0w"

    invoke-static {v13, v1}, Landroidx/compose/runtime/ComposerKt;->sourceInformation(Landroidx/compose/runtime/Composer;Ljava/lang/String;)V

    move/from16 v1, p7

    .local v1, "$dirty":I
    and-int/lit8 v2, v7, 0x6

    if-nez v2, :cond_1

    move-object/from16 v2, p0

    invoke-interface {v13, v2}, Landroidx/compose/runtime/Composer;->changed(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_0

    const/4 v3, 0x4

    goto :goto_0

    :cond_0
    const/4 v3, 0x2

    :goto_0
    or-int/2addr v1, v3

    goto :goto_1

    :cond_1
    move-object/from16 v2, p0

    :goto_1
    and-int/lit8 v3, v7, 0x30

    if-nez v3, :cond_3

    move-object/from16 v3, p1

    invoke-interface {v13, v3}, Landroidx/compose/runtime/Composer;->changed(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_2

    const/16 v5, 0x20

    goto :goto_2

    :cond_2
    const/16 v5, 0x10

    :goto_2
    or-int/2addr v1, v5

    goto :goto_3

    :cond_3
    move-object/from16 v3, p1

    :goto_3
    and-int/lit16 v5, v7, 0x180

    if-nez v5, :cond_5

    move-object/from16 v5, p2

    invoke-interface {v13, v5}, Landroidx/compose/runtime/Composer;->changedInstance(Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_4

    const/16 v6, 0x100

    goto :goto_4

    :cond_4
    const/16 v6, 0x80

    :goto_4
    or-int/2addr v1, v6

    goto :goto_5

    :cond_5
    move-object/from16 v5, p2

    :goto_5
    and-int/lit16 v6, v7, 0xc00

    if-nez v6, :cond_7

    invoke-interface {v13, v4}, Landroidx/compose/runtime/Composer;->changed(Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_6

    const/16 v6, 0x800

    goto :goto_6

    :cond_6
    const/16 v6, 0x400

    :goto_6
    or-int/2addr v1, v6

    :cond_7
    and-int/lit8 v6, p8, 0x10

    if-eqz v6, :cond_8

    or-int/lit16 v1, v1, 0x6000

    move-object/from16 v8, p4

    goto :goto_8

    :cond_8
    and-int/lit16 v8, v7, 0x6000

    if-nez v8, :cond_a

    move-object/from16 v8, p4

    invoke-interface {v13, v8}, Landroidx/compose/runtime/Composer;->changed(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_9

    const/16 v9, 0x4000

    goto :goto_7

    :cond_9
    const/16 v9, 0x2000

    :goto_7
    or-int/2addr v1, v9

    goto :goto_8

    :cond_a
    move-object/from16 v8, p4

    :goto_8
    and-int/lit8 v9, p8, 0x20

    const/high16 v10, 0x30000

    if-eqz v9, :cond_b

    or-int/2addr v1, v10

    move-object/from16 v10, p5

    goto :goto_a

    :cond_b
    and-int/2addr v10, v7

    if-nez v10, :cond_d

    move-object/from16 v10, p5

    invoke-interface {v13, v10}, Landroidx/compose/runtime/Composer;->changed(Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_c

    const/high16 v11, 0x20000

    goto :goto_9

    :cond_c
    const/high16 v11, 0x10000

    :goto_9
    or-int/2addr v1, v11

    goto :goto_a

    :cond_d
    move-object/from16 v10, p5

    :goto_a
    const v11, 0x12493

    and-int/2addr v11, v1

    const v12, 0x12492

    if-ne v11, v12, :cond_f

    invoke-interface {v13}, Landroidx/compose/runtime/Composer;->getSkipping()Z

    move-result v11

    if-nez v11, :cond_e

    goto :goto_b

    .line 164
    :cond_e
    invoke-interface {v13}, Landroidx/compose/runtime/Composer;->skipToGroupEnd()V

    move/from16 p6, v1

    move-object v5, v8

    move-object v6, v10

    goto/16 :goto_19

    .line 172
    :cond_f
    :goto_b
    if-eqz v6, :cond_10

    .line 170
    sget-object v6, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v6, Landroidx/compose/ui/Modifier;

    .end local p4    # "modifier":Landroidx/compose/ui/Modifier;
    .local v6, "modifier":Landroidx/compose/ui/Modifier;
    goto :goto_c

    .line 172
    .end local v6    # "modifier":Landroidx/compose/ui/Modifier;
    .restart local p4    # "modifier":Landroidx/compose/ui/Modifier;
    :cond_10
    move-object v6, v8

    .line 170
    .end local p4    # "modifier":Landroidx/compose/ui/Modifier;
    .restart local v6    # "modifier":Landroidx/compose/ui/Modifier;
    :goto_c
    if-eqz v9, :cond_11

    .line 171
    const/4 v8, 0x0

    .end local p5    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v8, "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    goto :goto_d

    .line 170
    .end local v8    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .restart local p5    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    :cond_11
    move-object v8, v10

    .line 171
    .end local p5    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .restart local v8    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    :goto_d
    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->isTraceInProgress()Z

    move-result v9

    if-eqz v9, :cond_12

    const/4 v9, -0x1

    const-string v10, "com.example.localcast.ui.common.DeviceSelectionButton (DeviceSetupScreen.kt:171)"

    invoke-static {v0, v1, v9, v10}, Landroidx/compose/runtime/ComposerKt;->traceEventStart(IIILjava/lang/String;)V

    .line 173
    :cond_12
    const v0, 0x3140c6ba

    const-string v9, "CC(remember):DeviceSetupScreen.kt#9igjgp"

    invoke-static {v13, v0, v9}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    const/4 v0, 0x0

    .local v0, "invalid\\1":Z
    move-object v9, v13

    .local v9, "$this$cache\\1":Landroidx/compose/runtime/Composer;
    const/4 v10, 0x0

    .line 332
    .local v10, "$i$f$cache\\1\\173":I
    invoke-interface {v9}, Landroidx/compose/runtime/Composer;->rememberedValue()Ljava/lang/Object;

    move-result-object v11

    .local v11, "it\\1":Ljava/lang/Object;
    const/4 v12, 0x0

    .line 333
    .local v12, "$i$a$-let-ComposerKt$cache$1\\2\\332\\1":I
    sget-object v14, Landroidx/compose/runtime/Composer;->Companion:Landroidx/compose/runtime/Composer$Companion;

    invoke-virtual {v14}, Landroidx/compose/runtime/Composer$Companion;->getEmpty()Ljava/lang/Object;

    move-result-object v14

    if-ne v11, v14, :cond_13

    .line 334
    const/4 v14, 0x0

    .line 173
    .local v14, "$i$a$-cache-DeviceSetupScreenKt$DeviceSelectionButton$interactionSource$1\\3\\334\\0":I
    invoke-static {}, Landroidx/compose/foundation/interaction/InteractionSourceKt;->MutableInteractionSource()Landroidx/compose/foundation/interaction/MutableInteractionSource;

    move-result-object v14

    .line 334
    .end local v14    # "$i$a$-cache-DeviceSetupScreenKt$DeviceSelectionButton$interactionSource$1\\3\\334\\0":I
    nop

    .line 335
    .local v14, "value\\2":Ljava/lang/Object;
    invoke-interface {v9, v14}, Landroidx/compose/runtime/Composer;->updateRememberedValue(Ljava/lang/Object;)V

    .line 336
    nop

    .end local v14    # "value\\2":Ljava/lang/Object;
    goto :goto_e

    .line 337
    :cond_13
    move-object v14, v11

    .line 333
    :goto_e
    nop

    .line 332
    .end local v11    # "it\\1":Ljava/lang/Object;
    .end local v12    # "$i$a$-let-ComposerKt$cache$1\\2\\332\\1":I
    nop

    .line 173
    .end local v0    # "invalid\\1":Z
    .end local v9    # "$this$cache\\1":Landroidx/compose/runtime/Composer;
    .end local v10    # "$i$f$cache\\1\\173":I
    move-object v0, v14

    check-cast v0, Landroidx/compose/foundation/interaction/MutableInteractionSource;

    .local v0, "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    invoke-static {v13}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 174
    move-object v9, v0

    check-cast v9, Landroidx/compose/foundation/interaction/InteractionSource;

    const/4 v10, 0x6

    invoke-static {v9, v13, v10}, Landroidx/compose/foundation/interaction/FocusInteractionKt;->collectIsFocusedAsState(Landroidx/compose/foundation/interaction/InteractionSource;Landroidx/compose/runtime/Composer;I)Landroidx/compose/runtime/State;

    move-result-object v39

    .line 177
    .local v39, "isFocused$delegate":Landroidx/compose/runtime/State;
    invoke-static/range {v39 .. v39}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton$lambda$6(Landroidx/compose/runtime/State;)Z

    move-result v9

    if-eqz v9, :cond_14

    const v9, 0x3f851eb8    # 1.04f

    goto :goto_f

    :cond_14
    const/high16 v9, 0x3f800000    # 1.0f

    .line 178
    :goto_f
    nop

    .line 176
    move-object v11, v8

    move v8, v9

    .end local v8    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v11, "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    const/4 v9, 0x0

    move v12, v10

    const/4 v10, 0x0

    move-object v14, v11

    .end local v11    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v14, "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    const-string v11, "btnScale"

    move v15, v12

    const/4 v12, 0x0

    move-object/from16 v16, v14

    .end local v14    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v16, "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    const/16 v14, 0xc00

    move/from16 v17, v15

    const/16 v15, 0x16

    move-object/from16 p4, v0

    move/from16 p6, v1

    move-object/from16 v0, v16

    move/from16 v1, v17

    .end local v1    # "$dirty":I
    .end local v16    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v0, "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local p4, "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    .local p6, "$dirty":I
    invoke-static/range {v8 .. v15}, Landroidx/compose/animation/core/AnimateAsStateKt;->animateFloatAsState(FLandroidx/compose/animation/core/AnimationSpec;FLjava/lang/String;Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)Landroidx/compose/runtime/State;

    move-result-object v40

    .line 182
    .local v40, "scale$delegate":Landroidx/compose/runtime/State;
    invoke-static/range {v39 .. v39}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton$lambda$6(Landroidx/compose/runtime/State;)Z

    move-result v8

    if-eqz v8, :cond_15

    const-wide v8, 0xff254b8cL

    goto :goto_10

    :cond_15
    const-wide v8, 0xff1b3568L

    :goto_10
    invoke-static {v8, v9}, Landroidx/compose/ui/graphics/ColorKt;->Color(J)J

    move-result-wide v8

    .line 183
    nop

    .line 181
    const/4 v10, 0x0

    const-string v11, "btnColor"

    const/4 v12, 0x0

    const/16 v14, 0x180

    const/16 v15, 0xa

    invoke-static/range {v8 .. v15}, Landroidx/compose/animation/SingleValueAnimationKt;->animateColorAsState-euL9pac(JLandroidx/compose/animation/core/AnimationSpec;Ljava/lang/String;Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)Landroidx/compose/runtime/State;

    move-result-object v41

    .line 187
    .local v41, "containerColor$delegate":Landroidx/compose/runtime/State;
    invoke-static/range {v39 .. v39}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton$lambda$6(Landroidx/compose/runtime/State;)Z

    move-result v8

    if-eqz v8, :cond_16

    invoke-static {}, Lcom/example/ui/theme/ColorKt;->getCyanAccent()J

    move-result-wide v8

    goto :goto_11

    :cond_16
    const-wide v8, 0xff2a4a87L

    invoke-static {v8, v9}, Landroidx/compose/ui/graphics/ColorKt;->Color(J)J

    move-result-wide v8

    .line 188
    :goto_11
    nop

    .line 186
    const/4 v10, 0x0

    const-string v11, "btnBorder"

    const/4 v12, 0x0

    const/16 v14, 0x180

    const/16 v15, 0xa

    invoke-static/range {v8 .. v15}, Landroidx/compose/animation/SingleValueAnimationKt;->animateColorAsState-euL9pac(JLandroidx/compose/animation/core/AnimationSpec;Ljava/lang/String;Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)Landroidx/compose/runtime/State;

    move-result-object v8

    .line 191
    .local v8, "borderColor$delegate":Landroidx/compose/runtime/State;
    nop

    .line 192
    invoke-static/range {v40 .. v40}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton$lambda$7(Landroidx/compose/runtime/State;)F

    move-result v9

    invoke-static {v6, v9}, Landroidx/compose/ui/draw/ScaleKt;->scale(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;

    move-result-object v9

    .line 193
    const/16 v10, 0xc

    .local v10, "$this$dp\\4":I
    const/4 v11, 0x0

    .line 338
    .local v11, "$i$f$getDp\\4\\193":I
    int-to-float v12, v10

    invoke-static {v12}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v10

    .line 193
    .end local v10    # "$this$dp\\4":I
    .end local v11    # "$i$f$getDp\\4\\193":I
    invoke-static {v10}, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-0680j_4(F)Landroidx/compose/foundation/shape/RoundedCornerShape;

    move-result-object v10

    check-cast v10, Landroidx/compose/ui/graphics/Shape;

    invoke-static {v9, v10}, Landroidx/compose/ui/draw/ClipKt;->clip(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;

    move-result-object v14

    .line 194
    invoke-static/range {v41 .. v41}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton$lambda$8(Landroidx/compose/runtime/State;)J

    move-result-wide v15

    const/16 v18, 0x2

    const/16 v19, 0x0

    const/16 v17, 0x0

    invoke-static/range {v14 .. v19}, Landroidx/compose/foundation/BackgroundKt;->background-bw27NRU$default(Landroidx/compose/ui/Modifier;JLandroidx/compose/ui/graphics/Shape;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v9

    .line 196
    invoke-static/range {v39 .. v39}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton$lambda$6(Landroidx/compose/runtime/State;)Z

    move-result v10

    if-eqz v10, :cond_17

    const/4 v10, 0x3

    .local v10, "$this$dp\\5":I
    const/4 v11, 0x0

    .line 339
    .local v11, "$i$f$getDp\\5\\196":I
    int-to-float v12, v10

    invoke-static {v12}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v10

    .end local v10    # "$this$dp\\5":I
    .end local v11    # "$i$f$getDp\\5\\196":I
    goto :goto_12

    .line 196
    :cond_17
    const/4 v10, 0x1

    .local v10, "$this$dp\\6":I
    const/4 v11, 0x0

    .line 339
    .local v11, "$i$f$getDp\\6\\196":I
    int-to-float v12, v10

    invoke-static {v12}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v12

    move v10, v12

    .line 197
    .end local v10    # "$this$dp\\6":I
    .end local v11    # "$i$f$getDp\\6\\196":I
    :goto_12
    invoke-static {v8}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton$lambda$9(Landroidx/compose/runtime/State;)J

    move-result-wide v11

    .line 198
    const/16 v14, 0xc

    .local v14, "$this$dp\\7":I
    const/4 v15, 0x0

    .line 340
    .local v15, "$i$f$getDp\\7\\198":I
    move/from16 p5, v1

    int-to-float v1, v14

    invoke-static {v1}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v1

    .line 198
    .end local v14    # "$this$dp\\7":I
    .end local v15    # "$i$f$getDp\\7\\198":I
    invoke-static {v1}, Landroidx/compose/foundation/shape/RoundedCornerShapeKt;->RoundedCornerShape-0680j_4(F)Landroidx/compose/foundation/shape/RoundedCornerShape;

    move-result-object v1

    check-cast v1, Landroidx/compose/ui/graphics/Shape;

    .line 195
    invoke-static {v9, v10, v11, v12, v1}, Landroidx/compose/foundation/BorderKt;->border-xT4_qwU(Landroidx/compose/ui/Modifier;FJLandroidx/compose/ui/graphics/Shape;)Landroidx/compose/ui/Modifier;

    move-result-object v14

    .line 201
    nop

    .line 202
    sget-object v1, Landroidx/compose/ui/graphics/Color;->Companion:Landroidx/compose/ui/graphics/Color$Companion;

    invoke-virtual {v1}, Landroidx/compose/ui/graphics/Color$Companion;->getWhite-0d7_KjU()J

    move-result-wide v17

    const/16 v19, 0x3

    const/16 v20, 0x0

    const/4 v15, 0x0

    const/16 v16, 0x0

    invoke-static/range {v15 .. v20}, Landroidx/compose/material3/RippleKt;->ripple-H2RKhps$default(ZFJILjava/lang/Object;)Landroidx/compose/foundation/IndicationNodeFactory;

    move-result-object v1

    move-object/from16 v16, v1

    check-cast v16, Landroidx/compose/foundation/Indication;

    .line 200
    nop

    .line 203
    nop

    .line 200
    const/16 v21, 0x1c

    const/16 v22, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    move-object/from16 v15, p4

    move-object/from16 v20, v5

    .end local p4    # "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    .local v15, "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    invoke-static/range {v14 .. v22}, Landroidx/compose/foundation/ClickableKt;->clickable-O2vRcR0$default(Landroidx/compose/ui/Modifier;Landroidx/compose/foundation/interaction/MutableInteractionSource;Landroidx/compose/foundation/Indication;ZLjava/lang/String;Landroidx/compose/ui/semantics/Role;Lkotlin/jvm/functions/Function0;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v1

    .line 205
    move-object v5, v15

    .end local v15    # "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    .local v5, "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    const/4 v9, 0x0

    const/4 v10, 0x0

    const/4 v11, 0x1

    invoke-static {v1, v10, v5, v11, v9}, Landroidx/compose/foundation/FocusableKt;->focusable$default(Landroidx/compose/ui/Modifier;ZLandroidx/compose/foundation/interaction/MutableInteractionSource;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v1

    .line 206
    invoke-static {v1, v4}, Landroidx/compose/ui/platform/TestTagKt;->testTag(Landroidx/compose/ui/Modifier;Ljava/lang/String;)Landroidx/compose/ui/Modifier;

    move-result-object v1

    .line 207
    const/16 v9, 0x14

    .local v9, "$this$dp\\8":I
    const/4 v12, 0x0

    .line 341
    .local v12, "$i$f$getDp\\8\\207":I
    int-to-float v14, v9

    invoke-static {v14}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v9

    .line 207
    .end local v9    # "$this$dp\\8":I
    .end local v12    # "$i$f$getDp\\8\\207":I
    const/16 v12, 0x18

    .local v12, "$this$dp\\9":I
    const/4 v14, 0x0

    .line 341
    .local v14, "$i$f$getDp\\9\\207":I
    int-to-float v15, v12

    invoke-static {v15}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v12

    .line 207
    .end local v12    # "$this$dp\\9":I
    .end local v14    # "$i$f$getDp\\9\\207":I
    nop

    .line 206
    nop

    .line 207
    invoke-static {v1, v12, v9}, Landroidx/compose/foundation/layout/PaddingKt;->padding-VpY3zN4(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;

    move-result-object v1

    .line 191
    nop

    .line 209
    .local v1, "itemModifier":Landroidx/compose/ui/Modifier;
    if-eqz v0, :cond_18

    .line 210
    invoke-static {v1, v0}, Landroidx/compose/ui/focus/FocusRequesterModifierKt;->focusRequester(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/focus/FocusRequester;)Landroidx/compose/ui/Modifier;

    move-result-object v1

    .line 214
    :cond_18
    nop

    .line 215
    sget-object v9, Landroidx/compose/ui/Alignment;->Companion:Landroidx/compose/ui/Alignment$Companion;

    invoke-virtual {v9}, Landroidx/compose/ui/Alignment$Companion;->getCenter()Landroidx/compose/ui/Alignment;

    move-result-object v9

    .line 213
    move-object v12, v1

    .local v9, "contentAlignment\\10":Landroidx/compose/ui/Alignment;
    .local v12, "modifier\\10":Landroidx/compose/ui/Modifier;
    move-object v14, v13

    .local v14, "$composer\\10":Landroidx/compose/runtime/Composer;
    const/16 v15, 0x30

    move/from16 v42, v15

    .local v42, "$changed\\10":I
    const/16 v43, 0x0

    .line 342
    .local v43, "$i$f$Box\\10\\213":I
    const v15, 0x2bb5b5d7

    move/from16 p4, v11

    const-string v11, "CC(Box)P(2,1,3)72@3384L130:Box.kt#2w3rfo"

    invoke-static {v14, v15, v11}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 343
    const/4 v11, 0x0

    .line 346
    .local v11, "propagateMinConstraints\\10":Z
    invoke-static {v9, v11}, Landroidx/compose/foundation/layout/BoxKt;->maybeCachedBoxMeasurePolicy(Landroidx/compose/ui/Alignment;Z)Landroidx/compose/ui/layout/MeasurePolicy;

    move-result-object v15

    .local v15, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    shl-int/lit8 v16, v42, 0x3

    and-int/lit8 v16, v16, 0x70

    .line 347
    move/from16 v44, v16

    .local v44, "$changed\\11":I
    const/16 v45, 0x0

    .line 348
    .local v45, "$i$f$Layout\\11\\347":I
    const v10, -0x4ee9b9da

    move-object/from16 v46, v0

    .end local v0    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v46, "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    const-string v0, "CC(Layout)P(!1,2)78@3182L23,81@3333L411:Layout.kt#80mrfh"

    invoke-static {v14, v10, v0}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 349
    const/4 v10, 0x0

    invoke-static {v14, v10}, Landroidx/compose/runtime/ComposablesKt;->getCurrentCompositeKeyHash(Landroidx/compose/runtime/Composer;I)I

    move-result v47

    .line 350
    .local v47, "compositeKeyHash\\11":I
    invoke-interface {v14}, Landroidx/compose/runtime/Composer;->getCurrentCompositionLocalMap()Landroidx/compose/runtime/CompositionLocalMap;

    move-result-object v10

    .line 351
    .local v10, "localMap\\11":Landroidx/compose/runtime/CompositionLocalMap;
    move-object/from16 v48, v1

    .end local v1    # "itemModifier":Landroidx/compose/ui/Modifier;
    .local v48, "itemModifier":Landroidx/compose/ui/Modifier;
    invoke-static {v14, v12}, Landroidx/compose/ui/ComposedModifierKt;->materializeModifier(Landroidx/compose/runtime/Composer;Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;

    move-result-object v1

    .line 353
    .local v1, "materialized\\11":Landroidx/compose/ui/Modifier;
    sget-object v18, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual/range {v18 .. v18}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getConstructor()Lkotlin/jvm/functions/Function0;

    move-result-object v18

    shl-int/lit8 v2, v44, 0x6

    and-int/lit16 v2, v2, 0x380

    or-int/lit8 v2, v2, 0x6

    .line 352
    nop

    .local v2, "$changed\\12":I
    move-object/from16 v49, v18

    .local v49, "factory\\12":Lkotlin/jvm/functions/Function0;
    const/16 v50, 0x0

    .line 354
    .local v50, "$i$f$ReusableComposeNode\\12\\352":I
    move/from16 v51, v2

    .end local v2    # "$changed\\12":I
    .local v51, "$changed\\12":I
    const v2, -0x2942ffcf

    const-string v3, "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp"

    invoke-static {v14, v2, v3}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 355
    invoke-interface {v14}, Landroidx/compose/runtime/Composer;->getApplier()Landroidx/compose/runtime/Applier;

    move-result-object v2

    instance-of v2, v2, Landroidx/compose/runtime/Applier;

    if-nez v2, :cond_19

    invoke-static {}, Landroidx/compose/runtime/ComposablesKt;->invalidApplier()V

    .line 356
    :cond_19
    invoke-interface {v14}, Landroidx/compose/runtime/Composer;->startReusableNode()V

    .line 357
    invoke-interface {v14}, Landroidx/compose/runtime/Composer;->getInserting()Z

    move-result v2

    if-eqz v2, :cond_1a

    .line 358
    move-object/from16 v2, v49

    .end local v49    # "factory\\12":Lkotlin/jvm/functions/Function0;
    .local v2, "factory\\12":Lkotlin/jvm/functions/Function0;
    invoke-interface {v14, v2}, Landroidx/compose/runtime/Composer;->createNode(Lkotlin/jvm/functions/Function0;)V

    goto :goto_13

    .line 360
    .end local v2    # "factory\\12":Lkotlin/jvm/functions/Function0;
    .restart local v49    # "factory\\12":Lkotlin/jvm/functions/Function0;
    :cond_1a
    move-object/from16 v2, v49

    .end local v49    # "factory\\12":Lkotlin/jvm/functions/Function0;
    .restart local v2    # "factory\\12":Lkotlin/jvm/functions/Function0;
    invoke-interface {v14}, Landroidx/compose/runtime/Composer;->useNode()V

    .line 362
    :goto_13
    move-object/from16 v49, v2

    .end local v2    # "factory\\12":Lkotlin/jvm/functions/Function0;
    .restart local v49    # "factory\\12":Lkotlin/jvm/functions/Function0;
    invoke-static {v14}, Landroidx/compose/runtime/Updater;->constructor-impl(Landroidx/compose/runtime/Composer;)Landroidx/compose/runtime/Composer;

    move-result-object v2

    .local v2, "$this$Layout_u24lambda_u240\\13":Landroidx/compose/runtime/Composer;
    const/16 v19, 0x0

    .line 363
    .local v19, "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\13\\362\\11":I
    sget-object v20, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual/range {v20 .. v20}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetMeasurePolicy()Lkotlin/jvm/functions/Function2;

    move-result-object v4

    invoke-static {v2, v15, v4}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 364
    sget-object v4, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v4}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetResolvedCompositionLocals()Lkotlin/jvm/functions/Function2;

    move-result-object v4

    invoke-static {v2, v10, v4}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 366
    sget-object v4, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v4}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetCompositeKeyHash()Lkotlin/jvm/functions/Function2;

    move-result-object v4

    .local v4, "block\\14":Lkotlin/jvm/functions/Function2;
    const/16 v20, 0x0

    .line 367
    .local v20, "$i$f$set-impl\\14\\366":I
    move-object/from16 v21, v2

    .local v21, "$this$set_impl_u24lambda_u240\\14":Landroidx/compose/runtime/Composer;
    const/16 v22, 0x0

    .line 368
    .local v22, "$i$a$-with-Updater$set$1\\15\\367\\14":I
    invoke-interface/range {v21 .. v21}, Landroidx/compose/runtime/Composer;->getInserting()Z

    move-result v23

    if-nez v23, :cond_1c

    move-object/from16 v52, v5

    .end local v5    # "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    .local v52, "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    invoke-interface/range {v21 .. v21}, Landroidx/compose/runtime/Composer;->rememberedValue()Ljava/lang/Object;

    move-result-object v5

    move-object/from16 v53, v6

    .end local v6    # "modifier":Landroidx/compose/ui/Modifier;
    .local v53, "modifier":Landroidx/compose/ui/Modifier;
    invoke-static/range {v47 .. v47}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    invoke-static {v5, v6}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v5

    if-nez v5, :cond_1b

    goto :goto_14

    :cond_1b
    move-object/from16 v6, v21

    goto :goto_15

    .end local v52    # "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    .end local v53    # "modifier":Landroidx/compose/ui/Modifier;
    .restart local v5    # "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    .restart local v6    # "modifier":Landroidx/compose/ui/Modifier;
    :cond_1c
    move-object/from16 v52, v5

    move-object/from16 v53, v6

    .line 369
    .end local v5    # "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    .end local v6    # "modifier":Landroidx/compose/ui/Modifier;
    .restart local v52    # "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    .restart local v53    # "modifier":Landroidx/compose/ui/Modifier;
    :goto_14
    invoke-static/range {v47 .. v47}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    move-object/from16 v6, v21

    .end local v21    # "$this$set_impl_u24lambda_u240\\14":Landroidx/compose/runtime/Composer;
    .local v6, "$this$set_impl_u24lambda_u240\\14":Landroidx/compose/runtime/Composer;
    invoke-interface {v6, v5}, Landroidx/compose/runtime/Composer;->updateRememberedValue(Ljava/lang/Object;)V

    .line 370
    invoke-static/range {v47 .. v47}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    invoke-interface {v2, v5, v4}, Landroidx/compose/runtime/Composer;->apply(Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 372
    :goto_15
    nop

    .line 367
    .end local v6    # "$this$set_impl_u24lambda_u240\\14":Landroidx/compose/runtime/Composer;
    .end local v22    # "$i$a$-with-Updater$set$1\\15\\367\\14":I
    nop

    .line 372
    nop

    .line 373
    .end local v4    # "block\\14":Lkotlin/jvm/functions/Function2;
    .end local v20    # "$i$f$set-impl\\14\\366":I
    sget-object v4, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v4}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetModifier()Lkotlin/jvm/functions/Function2;

    move-result-object v4

    invoke-static {v2, v1, v4}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 374
    nop

    .line 362
    .end local v2    # "$this$Layout_u24lambda_u240\\13":Landroidx/compose/runtime/Composer;
    .end local v19    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\13\\362\\11":I
    nop

    .line 375
    shr-int/lit8 v2, v51, 0x6

    and-int/lit8 v2, v2, 0xe

    .local v2, "$changed\\16":I
    move-object v4, v14

    .local v4, "$composer\\16":Landroidx/compose/runtime/Composer;
    const/4 v5, 0x0

    .line 376
    .local v5, "$i$a$-Layout-BoxKt$Box$1\\16\\375\\10":I
    const v6, -0x7ff519f7    # -1.000876E-39f

    move-object/from16 v54, v1

    .end local v1    # "materialized\\11":Landroidx/compose/ui/Modifier;
    .local v54, "materialized\\11":Landroidx/compose/ui/Modifier;
    const-string v1, "C73@3429L9:Box.kt#2w3rfo"

    invoke-static {v4, v6, v1}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    sget-object v1, Landroidx/compose/foundation/layout/BoxScopeInstance;->INSTANCE:Landroidx/compose/foundation/layout/BoxScopeInstance;

    shr-int/lit8 v6, v42, 0x6

    and-int/lit8 v6, v6, 0x70

    or-int/lit8 v6, v6, 0x6

    .local v6, "$changed\\17":I
    check-cast v1, Landroidx/compose/foundation/layout/BoxScope;

    .local v1, "$this$DeviceSelectionButton_u24lambda_u2411\\17":Landroidx/compose/foundation/layout/BoxScope;
    move-object/from16 v55, v4

    .local v55, "$composer\\17":Landroidx/compose/runtime/Composer;
    const/16 v56, 0x0

    .line 217
    .local v56, "$i$a$-Box-DeviceSetupScreenKt$DeviceSelectionButton$1\\17\\376\\0":I
    move-object/from16 v57, v1

    .end local v1    # "$this$DeviceSelectionButton_u24lambda_u2411\\17":Landroidx/compose/foundation/layout/BoxScope;
    .local v57, "$this$DeviceSelectionButton_u24lambda_u2411\\17":Landroidx/compose/foundation/layout/BoxScope;
    const v1, 0x572e074c

    move/from16 v58, v2

    .end local v2    # "$changed\\16":I
    .local v58, "$changed\\16":I
    const-string v2, "C216@7546L606:DeviceSetupScreen.kt#u0yh0w"

    move-object/from16 v19, v15

    move-object/from16 v15, v55

    .end local v55    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v15, "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v19, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    invoke-static {v15, v1, v2}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 218
    sget-object v1, Landroidx/compose/ui/Alignment;->Companion:Landroidx/compose/ui/Alignment$Companion;

    invoke-virtual {v1}, Landroidx/compose/ui/Alignment$Companion;->getCenterVertically()Landroidx/compose/ui/Alignment$Vertical;

    move-result-object v1

    .line 219
    sget-object v2, Landroidx/compose/foundation/layout/Arrangement;->INSTANCE:Landroidx/compose/foundation/layout/Arrangement;

    invoke-virtual {v2}, Landroidx/compose/foundation/layout/Arrangement;->getCenter()Landroidx/compose/foundation/layout/Arrangement$HorizontalOrVertical;

    move-result-object v2

    check-cast v2, Landroidx/compose/foundation/layout/Arrangement$Horizontal;

    .line 218
    nop

    .line 217
    nop

    .local v55, "$composer\\18":Landroidx/compose/runtime/Composer;
    const/16 v20, 0x1b0

    move/from16 v59, v20

    .local v1, "verticalAlignment\\18":Landroidx/compose/ui/Alignment$Vertical;
    .local v2, "horizontalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Horizontal;
    .local v59, "$changed\\18":I
    const/16 v60, 0x0

    .line 377
    .local v60, "$i$f$Row\\18\\217":I
    move-object/from16 v61, v4

    .end local v4    # "$composer\\16":Landroidx/compose/runtime/Composer;
    .local v61, "$composer\\16":Landroidx/compose/runtime/Composer;
    const v4, 0x2952b718

    move/from16 v62, v5

    .end local v5    # "$i$a$-Layout-BoxKt$Box$1\\16\\375\\10":I
    .local v62, "$i$a$-Layout-BoxKt$Box$1\\16\\375\\10":I
    const-string v5, "CC(Row)P(2,1,3)98@4939L58,99@5002L130:Row.kt#2w3rfo"

    move-object/from16 v20, v15

    .end local v55    # "$composer\\18":Landroidx/compose/runtime/Composer;
    .local v15, "$composer\\18":Landroidx/compose/runtime/Composer;
    .local v20, "$composer\\17":Landroidx/compose/runtime/Composer;
    invoke-static {v15, v4, v5}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 378
    sget-object v4, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v4, Landroidx/compose/ui/Modifier;

    .line 383
    .local v4, "modifier\\18":Landroidx/compose/ui/Modifier;
    shr-int/lit8 v5, v59, 0x3

    and-int/lit8 v5, v5, 0xe

    shr-int/lit8 v21, v59, 0x3

    and-int/lit8 v21, v21, 0x70

    or-int v5, v5, v21

    invoke-static {v2, v1, v15, v5}, Landroidx/compose/foundation/layout/RowKt;->rowMeasurePolicy(Landroidx/compose/foundation/layout/Arrangement$Horizontal;Landroidx/compose/ui/Alignment$Vertical;Landroidx/compose/runtime/Composer;I)Landroidx/compose/ui/layout/MeasurePolicy;

    move-result-object v5

    .local v5, "measurePolicy\\18":Landroidx/compose/ui/layout/MeasurePolicy;
    shl-int/lit8 v21, v59, 0x3

    and-int/lit8 v21, v21, 0x70

    .line 384
    move/from16 v55, v21

    .local v55, "$changed\\19":I
    const/16 v63, 0x0

    .line 385
    .local v63, "$i$f$Layout\\19\\384":I
    move-object/from16 v64, v1

    const v1, -0x4ee9b9da

    .end local v1    # "verticalAlignment\\18":Landroidx/compose/ui/Alignment$Vertical;
    .local v64, "verticalAlignment\\18":Landroidx/compose/ui/Alignment$Vertical;
    invoke-static {v15, v1, v0}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 386
    const/4 v0, 0x0

    invoke-static {v15, v0}, Landroidx/compose/runtime/ComposablesKt;->getCurrentCompositeKeyHash(Landroidx/compose/runtime/Composer;I)I

    move-result v0

    .line 387
    .local v0, "compositeKeyHash\\19":I
    invoke-interface {v15}, Landroidx/compose/runtime/Composer;->getCurrentCompositionLocalMap()Landroidx/compose/runtime/CompositionLocalMap;

    move-result-object v1

    .line 388
    .local v1, "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    move/from16 v65, v0

    .end local v0    # "compositeKeyHash\\19":I
    .local v65, "compositeKeyHash\\19":I
    invoke-static {v15, v4}, Landroidx/compose/ui/ComposedModifierKt;->materializeModifier(Landroidx/compose/runtime/Composer;Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;

    move-result-object v0

    .line 390
    .local v0, "materialized\\19":Landroidx/compose/ui/Modifier;
    sget-object v16, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual/range {v16 .. v16}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getConstructor()Lkotlin/jvm/functions/Function0;

    move-result-object v16

    move-object/from16 v66, v2

    .end local v2    # "horizontalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Horizontal;
    .local v66, "horizontalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Horizontal;
    shl-int/lit8 v2, v55, 0x6

    and-int/lit16 v2, v2, 0x380

    or-int/lit8 v2, v2, 0x6

    .line 389
    nop

    .local v2, "$changed\\20":I
    move-object/from16 v67, v16

    .local v67, "factory\\20":Lkotlin/jvm/functions/Function0;
    const/16 v68, 0x0

    .line 391
    .local v68, "$i$f$ReusableComposeNode\\20\\389":I
    move/from16 v69, v2

    const v2, -0x2942ffcf

    .end local v2    # "$changed\\20":I
    .local v69, "$changed\\20":I
    invoke-static {v15, v2, v3}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 392
    invoke-interface {v15}, Landroidx/compose/runtime/Composer;->getApplier()Landroidx/compose/runtime/Applier;

    move-result-object v2

    instance-of v2, v2, Landroidx/compose/runtime/Applier;

    if-nez v2, :cond_1d

    invoke-static {}, Landroidx/compose/runtime/ComposablesKt;->invalidApplier()V

    .line 393
    :cond_1d
    invoke-interface {v15}, Landroidx/compose/runtime/Composer;->startReusableNode()V

    .line 394
    invoke-interface {v15}, Landroidx/compose/runtime/Composer;->getInserting()Z

    move-result v2

    if-eqz v2, :cond_1e

    .line 395
    move-object/from16 v2, v67

    .end local v67    # "factory\\20":Lkotlin/jvm/functions/Function0;
    .local v2, "factory\\20":Lkotlin/jvm/functions/Function0;
    invoke-interface {v15, v2}, Landroidx/compose/runtime/Composer;->createNode(Lkotlin/jvm/functions/Function0;)V

    goto :goto_16

    .line 397
    .end local v2    # "factory\\20":Lkotlin/jvm/functions/Function0;
    .restart local v67    # "factory\\20":Lkotlin/jvm/functions/Function0;
    :cond_1e
    move-object/from16 v2, v67

    .end local v67    # "factory\\20":Lkotlin/jvm/functions/Function0;
    .restart local v2    # "factory\\20":Lkotlin/jvm/functions/Function0;
    invoke-interface {v15}, Landroidx/compose/runtime/Composer;->useNode()V

    .line 399
    :goto_16
    invoke-static {v15}, Landroidx/compose/runtime/Updater;->constructor-impl(Landroidx/compose/runtime/Composer;)Landroidx/compose/runtime/Composer;

    move-result-object v3

    .local v3, "$this$Layout_u24lambda_u240\\21":Landroidx/compose/runtime/Composer;
    const/16 v16, 0x0

    .line 400
    .local v16, "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\399\\19":I
    sget-object v17, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    move-object/from16 v67, v2

    .end local v2    # "factory\\20":Lkotlin/jvm/functions/Function0;
    .restart local v67    # "factory\\20":Lkotlin/jvm/functions/Function0;
    invoke-virtual/range {v17 .. v17}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetMeasurePolicy()Lkotlin/jvm/functions/Function2;

    move-result-object v2

    invoke-static {v3, v5, v2}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 401
    sget-object v2, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v2}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetResolvedCompositionLocals()Lkotlin/jvm/functions/Function2;

    move-result-object v2

    invoke-static {v3, v1, v2}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 403
    sget-object v2, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v2}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetCompositeKeyHash()Lkotlin/jvm/functions/Function2;

    move-result-object v2

    .local v2, "block\\22":Lkotlin/jvm/functions/Function2;
    const/16 v17, 0x0

    .line 404
    .local v17, "$i$f$set-impl\\22\\403":I
    move-object/from16 v18, v3

    .local v18, "$this$set_impl_u24lambda_u240\\22":Landroidx/compose/runtime/Composer;
    const/16 v21, 0x0

    .line 405
    .local v21, "$i$a$-with-Updater$set$1\\23\\404\\22":I
    invoke-interface/range {v18 .. v18}, Landroidx/compose/runtime/Composer;->getInserting()Z

    move-result v22

    if-nez v22, :cond_20

    move-object/from16 v70, v1

    .end local v1    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .local v70, "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    invoke-interface/range {v18 .. v18}, Landroidx/compose/runtime/Composer;->rememberedValue()Ljava/lang/Object;

    move-result-object v1

    move-object/from16 v71, v4

    .end local v4    # "modifier\\18":Landroidx/compose/ui/Modifier;
    .local v71, "modifier\\18":Landroidx/compose/ui/Modifier;
    invoke-static/range {v65 .. v65}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    invoke-static {v1, v4}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_1f

    goto :goto_17

    :cond_1f
    move-object/from16 v4, v18

    goto :goto_18

    .end local v70    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .end local v71    # "modifier\\18":Landroidx/compose/ui/Modifier;
    .restart local v1    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .restart local v4    # "modifier\\18":Landroidx/compose/ui/Modifier;
    :cond_20
    move-object/from16 v70, v1

    move-object/from16 v71, v4

    .line 406
    .end local v1    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .end local v4    # "modifier\\18":Landroidx/compose/ui/Modifier;
    .restart local v70    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .restart local v71    # "modifier\\18":Landroidx/compose/ui/Modifier;
    :goto_17
    invoke-static/range {v65 .. v65}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    move-object/from16 v4, v18

    .end local v18    # "$this$set_impl_u24lambda_u240\\22":Landroidx/compose/runtime/Composer;
    .local v4, "$this$set_impl_u24lambda_u240\\22":Landroidx/compose/runtime/Composer;
    invoke-interface {v4, v1}, Landroidx/compose/runtime/Composer;->updateRememberedValue(Ljava/lang/Object;)V

    .line 407
    invoke-static/range {v65 .. v65}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    invoke-interface {v3, v1, v2}, Landroidx/compose/runtime/Composer;->apply(Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 409
    :goto_18
    nop

    .line 404
    .end local v4    # "$this$set_impl_u24lambda_u240\\22":Landroidx/compose/runtime/Composer;
    .end local v21    # "$i$a$-with-Updater$set$1\\23\\404\\22":I
    nop

    .line 409
    nop

    .line 410
    .end local v2    # "block\\22":Lkotlin/jvm/functions/Function2;
    .end local v17    # "$i$f$set-impl\\22\\403":I
    sget-object v1, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v1}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetModifier()Lkotlin/jvm/functions/Function2;

    move-result-object v1

    invoke-static {v3, v0, v1}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 411
    nop

    .line 399
    .end local v3    # "$this$Layout_u24lambda_u240\\21":Landroidx/compose/runtime/Composer;
    .end local v16    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\399\\19":I
    nop

    .line 412
    shr-int/lit8 v1, v69, 0x6

    and-int/lit8 v1, v1, 0xe

    .local v1, "$changed\\24":I
    move-object v2, v15

    .local v2, "$composer\\24":Landroidx/compose/runtime/Composer;
    const/4 v3, 0x0

    .line 413
    .local v3, "$i$a$-Layout-RowKt$Row$1\\24\\412\\18":I
    const v4, -0x18505826

    move-object/from16 v72, v0

    .end local v0    # "materialized\\19":Landroidx/compose/ui/Modifier;
    .local v72, "materialized\\19":Landroidx/compose/ui/Modifier;
    const-string v0, "C100@5047L9:Row.kt#2w3rfo"

    invoke-static {v2, v4, v0}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    sget-object v0, Landroidx/compose/foundation/layout/RowScopeInstance;->INSTANCE:Landroidx/compose/foundation/layout/RowScopeInstance;

    shr-int/lit8 v4, v59, 0x6

    and-int/lit8 v4, v4, 0x70

    or-int/lit8 v4, v4, 0x6

    .local v4, "$changed\\25":I
    check-cast v0, Landroidx/compose/foundation/layout/RowScope;

    .local v0, "$this$DeviceSelectionButton_u24lambda_u2411_u24lambda_u2410\\25":Landroidx/compose/foundation/layout/RowScope;
    move-object/from16 v35, v2

    .local v35, "$composer\\25":Landroidx/compose/runtime/Composer;
    const/16 v73, 0x0

    .line 221
    .local v73, "$i$a$-Row-DeviceSetupScreenKt$DeviceSelectionButton$1$1\\25\\413\\17":I
    move-object/from16 v74, v0

    .end local v0    # "$this$DeviceSelectionButton_u24lambda_u2411_u24lambda_u2410\\25":Landroidx/compose/foundation/layout/RowScope;
    .local v74, "$this$DeviceSelectionButton_u24lambda_u2411_u24lambda_u2410\\25":Landroidx/compose/foundation/layout/RowScope;
    const v0, -0x155ebabe

    move/from16 v75, v1

    .end local v1    # "$changed\\24":I
    .local v75, "$changed\\24":I
    const-string v1, "C220@7690L86,224@7789L40,227@7916L10,225@7842L300:DeviceSetupScreen.kt#u0yh0w"

    move-object/from16 v76, v2

    .end local v35    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v2, "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v76, "$composer\\24":Landroidx/compose/runtime/Composer;
    invoke-static {v2, v0, v1}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 222
    nop

    .line 223
    const/16 v0, 0x16

    invoke-static {v0}, Landroidx/compose/ui/unit/TextUnitKt;->getSp(I)J

    move-result-wide v0

    move-wide/from16 v16, v0

    and-int/lit8 v0, p6, 0xe

    or-int/lit16 v0, v0, 0xc00

    .line 221
    move-object v1, v15

    .end local v15    # "$composer\\18":Landroidx/compose/runtime/Composer;
    .local v1, "$composer\\18":Landroidx/compose/runtime/Composer;
    const/4 v15, 0x0

    move-object/from16 v21, v19

    move-wide/from16 v18, v16

    .end local v19    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v21, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    const-wide/16 v16, 0x0

    move-object/from16 v22, v20

    .end local v20    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v22, "$composer\\17":Landroidx/compose/runtime/Composer;
    const/16 v20, 0x0

    move-object/from16 v23, v21

    .end local v21    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v23, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    const/16 v21, 0x0

    move-object/from16 v24, v22

    .end local v22    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v24, "$composer\\17":Landroidx/compose/runtime/Composer;
    const/16 v22, 0x0

    move-object/from16 v25, v23

    move-object/from16 v26, v24

    .end local v23    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .end local v24    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v25, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v26, "$composer\\17":Landroidx/compose/runtime/Composer;
    const-wide/16 v23, 0x0

    move-object/from16 v27, v25

    .end local v25    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v27, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    const/16 v25, 0x0

    move-object/from16 v28, v26

    .end local v26    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v28, "$composer\\17":Landroidx/compose/runtime/Composer;
    const/16 v26, 0x0

    move-object/from16 v29, v27

    move-object/from16 v30, v28

    .end local v27    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .end local v28    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v29, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v30, "$composer\\17":Landroidx/compose/runtime/Composer;
    const-wide/16 v27, 0x0

    move-object/from16 v31, v29

    .end local v29    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v31, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    const/16 v29, 0x0

    move-object/from16 v32, v30

    .end local v30    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v32, "$composer\\17":Landroidx/compose/runtime/Composer;
    const/16 v30, 0x0

    move-object/from16 v33, v31

    .end local v31    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v33, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    const/16 v31, 0x0

    move-object/from16 v34, v32

    .end local v32    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v34, "$composer\\17":Landroidx/compose/runtime/Composer;
    const/16 v32, 0x0

    move-object/from16 v35, v33

    .end local v33    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v35, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    const/16 v33, 0x0

    move-object/from16 v36, v34

    .end local v34    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v36, "$composer\\17":Landroidx/compose/runtime/Composer;
    const/16 v34, 0x0

    const/16 v37, 0x0

    const v38, 0x1fff6

    move-object/from16 v77, v1

    move-object/from16 v1, v35

    move-object/from16 v35, v2

    move-object/from16 v2, v36

    move/from16 v36, v0

    move-object v0, v14

    move-object/from16 v14, p0

    .end local v14    # "$composer\\10":Landroidx/compose/runtime/Composer;
    .end local v36    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v0, "$composer\\10":Landroidx/compose/runtime/Composer;
    .local v1, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v2, "$composer\\17":Landroidx/compose/runtime/Composer;
    .local v35, "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v77, "$composer\\18":Landroidx/compose/runtime/Composer;
    invoke-static/range {v14 .. v38}, Landroidx/compose/material3/TextKt;->Text--4IGK_g(Ljava/lang/String;Landroidx/compose/ui/Modifier;JJLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V

    .line 225
    move-object/from16 v14, v35

    .end local v35    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v14, "$composer\\25":Landroidx/compose/runtime/Composer;
    sget-object v15, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v15, Landroidx/compose/ui/Modifier;

    move-object/from16 v78, v0

    .end local v0    # "$composer\\10":Landroidx/compose/runtime/Composer;
    .local v78, "$composer\\10":Landroidx/compose/runtime/Composer;
    const/16 v0, 0xe

    .local v0, "$this$dp\\26":I
    const/16 v16, 0x0

    .line 414
    .local v16, "$i$f$getDp\\26\\225":I
    move-object/from16 v79, v1

    .end local v1    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v79, "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    int-to-float v1, v0

    invoke-static {v1}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v0

    .line 225
    .end local v0    # "$this$dp\\26":I
    .end local v16    # "$i$f$getDp\\26\\225":I
    invoke-static {v15, v0}, Landroidx/compose/foundation/layout/SizeKt;->width-3ABfNKs(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;

    move-result-object v0

    move/from16 v15, p5

    invoke-static {v0, v14, v15}, Landroidx/compose/foundation/layout/SpacerKt;->Spacer(Landroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;I)V

    .line 228
    sget-object v0, Landroidx/compose/material3/MaterialTheme;->INSTANCE:Landroidx/compose/material3/MaterialTheme;

    sget v1, Landroidx/compose/material3/MaterialTheme;->$stable:I

    invoke-virtual {v0, v14, v1}, Landroidx/compose/material3/MaterialTheme;->getTypography(Landroidx/compose/runtime/Composer;I)Landroidx/compose/material3/Typography;

    move-result-object v0

    invoke-virtual {v0}, Landroidx/compose/material3/Typography;->getTitleMedium()Landroidx/compose/ui/text/TextStyle;

    move-result-object v80

    .line 229
    sget-object v0, Landroidx/compose/ui/text/font/FontWeight;->Companion:Landroidx/compose/ui/text/font/FontWeight$Companion;

    invoke-virtual {v0}, Landroidx/compose/ui/text/font/FontWeight$Companion;->getBold()Landroidx/compose/ui/text/font/FontWeight;

    move-result-object v85

    .line 230
    const/16 v0, 0x11

    invoke-static {v0}, Landroidx/compose/ui/unit/TextUnitKt;->getSp(I)J

    move-result-wide v83

    .line 231
    invoke-static/range {p4 .. p4}, Landroidx/compose/ui/unit/TextUnitKt;->getSp(I)J

    move-result-wide v90

    .line 228
    nop

    .line 230
    nop

    .line 229
    nop

    .line 228
    nop

    .line 231
    nop

    .line 228
    const v110, 0xffff79

    const/16 v111, 0x0

    const-wide/16 v81, 0x0

    const/16 v86, 0x0

    const/16 v87, 0x0

    const/16 v88, 0x0

    const/16 v89, 0x0

    const/16 v92, 0x0

    const/16 v93, 0x0

    const/16 v94, 0x0

    const-wide/16 v95, 0x0

    const/16 v97, 0x0

    const/16 v98, 0x0

    const/16 v99, 0x0

    const/16 v100, 0x0

    const/16 v101, 0x0

    const-wide/16 v102, 0x0

    const/16 v104, 0x0

    const/16 v105, 0x0

    const/16 v106, 0x0

    const/16 v107, 0x0

    const/16 v108, 0x0

    const/16 v109, 0x0

    invoke-static/range {v80 .. v111}, Landroidx/compose/ui/text/TextStyle;->copy-p1EtxEg$default(Landroidx/compose/ui/text/TextStyle;JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IIJLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;IILandroidx/compose/ui/text/style/TextMotion;ILjava/lang/Object;)Landroidx/compose/ui/text/TextStyle;

    move-result-object v34

    .line 233
    sget-object v0, Landroidx/compose/ui/graphics/Color;->Companion:Landroidx/compose/ui/graphics/Color$Companion;

    invoke-virtual {v0}, Landroidx/compose/ui/graphics/Color$Companion;->getWhite-0d7_KjU()J

    move-result-wide v16

    .line 227
    nop

    .line 233
    nop

    .line 228
    shr-int/lit8 v0, p6, 0x3

    and-int/lit8 v0, v0, 0xe

    or-int/lit16 v0, v0, 0x180

    .line 226
    const/4 v15, 0x0

    const-wide/16 v18, 0x0

    const v38, 0xfffa

    move/from16 v36, v0

    move-object/from16 v14, p1

    .end local v14    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .restart local v35    # "$composer\\25":Landroidx/compose/runtime/Composer;
    invoke-static/range {v14 .. v38}, Landroidx/compose/material3/TextKt;->Text--4IGK_g(Ljava/lang/String;Landroidx/compose/ui/Modifier;JJLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V

    .line 221
    invoke-static/range {v35 .. v35}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 235
    nop

    .line 413
    .end local v4    # "$changed\\25":I
    .end local v35    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .end local v73    # "$i$a$-Row-DeviceSetupScreenKt$DeviceSelectionButton$1$1\\25\\413\\17":I
    .end local v74    # "$this$DeviceSelectionButton_u24lambda_u2411_u24lambda_u2410\\25":Landroidx/compose/foundation/layout/RowScope;
    invoke-static/range {v76 .. v76}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 412
    .end local v3    # "$i$a$-Layout-RowKt$Row$1\\24\\412\\18":I
    .end local v75    # "$changed\\24":I
    .end local v76    # "$composer\\24":Landroidx/compose/runtime/Composer;
    nop

    .line 415
    invoke-interface/range {v77 .. v77}, Landroidx/compose/runtime/Composer;->endNode()V

    .line 391
    invoke-static/range {v77 .. v77}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 416
    nop

    .line 385
    .end local v67    # "factory\\20":Lkotlin/jvm/functions/Function0;
    .end local v68    # "$i$f$ReusableComposeNode\\20\\389":I
    .end local v69    # "$changed\\20":I
    invoke-static/range {v77 .. v77}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 417
    nop

    .line 377
    .end local v55    # "$changed\\19":I
    .end local v63    # "$i$f$Layout\\19\\384":I
    .end local v65    # "compositeKeyHash\\19":I
    .end local v70    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .end local v72    # "materialized\\19":Landroidx/compose/ui/Modifier;
    invoke-static/range {v77 .. v77}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 418
    nop

    .line 217
    .end local v5    # "measurePolicy\\18":Landroidx/compose/ui/layout/MeasurePolicy;
    .end local v59    # "$changed\\18":I
    .end local v60    # "$i$f$Row\\18\\217":I
    .end local v64    # "verticalAlignment\\18":Landroidx/compose/ui/Alignment$Vertical;
    .end local v66    # "horizontalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Horizontal;
    .end local v71    # "modifier\\18":Landroidx/compose/ui/Modifier;
    .end local v77    # "$composer\\18":Landroidx/compose/runtime/Composer;
    invoke-static {v2}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 236
    nop

    .line 376
    .end local v2    # "$composer\\17":Landroidx/compose/runtime/Composer;
    .end local v6    # "$changed\\17":I
    .end local v56    # "$i$a$-Box-DeviceSetupScreenKt$DeviceSelectionButton$1\\17\\376\\0":I
    .end local v57    # "$this$DeviceSelectionButton_u24lambda_u2411\\17":Landroidx/compose/foundation/layout/BoxScope;
    invoke-static/range {v61 .. v61}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 375
    .end local v58    # "$changed\\16":I
    .end local v61    # "$composer\\16":Landroidx/compose/runtime/Composer;
    .end local v62    # "$i$a$-Layout-BoxKt$Box$1\\16\\375\\10":I
    nop

    .line 419
    invoke-interface/range {v78 .. v78}, Landroidx/compose/runtime/Composer;->endNode()V

    .line 354
    invoke-static/range {v78 .. v78}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 420
    nop

    .line 348
    .end local v49    # "factory\\12":Lkotlin/jvm/functions/Function0;
    .end local v50    # "$i$f$ReusableComposeNode\\12\\352":I
    .end local v51    # "$changed\\12":I
    invoke-static/range {v78 .. v78}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 421
    nop

    .line 342
    .end local v10    # "localMap\\11":Landroidx/compose/runtime/CompositionLocalMap;
    .end local v44    # "$changed\\11":I
    .end local v45    # "$i$f$Layout\\11\\347":I
    .end local v47    # "compositeKeyHash\\11":I
    .end local v54    # "materialized\\11":Landroidx/compose/ui/Modifier;
    invoke-static/range {v78 .. v78}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 422
    nop

    .end local v9    # "contentAlignment\\10":Landroidx/compose/ui/Alignment;
    .end local v11    # "propagateMinConstraints\\10":Z
    .end local v12    # "modifier\\10":Landroidx/compose/ui/Modifier;
    .end local v42    # "$changed\\10":I
    .end local v43    # "$i$f$Box\\10\\213":I
    .end local v78    # "$composer\\10":Landroidx/compose/runtime/Composer;
    .end local v79    # "measurePolicy\\10":Landroidx/compose/ui/layout/MeasurePolicy;
    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->isTraceInProgress()Z

    move-result v0

    if-eqz v0, :cond_21

    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->traceEventEnd()V

    .line 237
    .end local v8    # "borderColor$delegate":Landroidx/compose/runtime/State;
    .end local v39    # "isFocused$delegate":Landroidx/compose/runtime/State;
    .end local v40    # "scale$delegate":Landroidx/compose/runtime/State;
    .end local v41    # "containerColor$delegate":Landroidx/compose/runtime/State;
    .end local v48    # "itemModifier":Landroidx/compose/ui/Modifier;
    .end local v52    # "interactionSource":Landroidx/compose/foundation/interaction/MutableInteractionSource;
    :cond_21
    move-object/from16 v6, v46

    move-object/from16 v5, v53

    .end local v46    # "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .end local v53    # "modifier":Landroidx/compose/ui/Modifier;
    .local v5, "modifier":Landroidx/compose/ui/Modifier;
    .local v6, "focusRequester":Landroidx/compose/ui/focus/FocusRequester;
    :goto_19
    invoke-interface {v13}, Landroidx/compose/runtime/Composer;->endRestartGroup()Landroidx/compose/runtime/ScopeUpdateScope;

    move-result-object v9

    if-eqz v9, :cond_22

    new-instance v0, Lcom/example/localcast/ui/common/DeviceSetupScreenKt$$ExternalSyntheticLambda1;

    move-object/from16 v1, p0

    move-object/from16 v2, p1

    move-object/from16 v3, p2

    move-object/from16 v4, p3

    move/from16 v10, p6

    move/from16 v8, p8

    .end local p6    # "$dirty":I
    .local v10, "$dirty":I
    invoke-direct/range {v0 .. v8}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt$$ExternalSyntheticLambda1;-><init>(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Ljava/lang/String;Landroidx/compose/ui/Modifier;Landroidx/compose/ui/focus/FocusRequester;II)V

    invoke-interface {v9, v0}, Landroidx/compose/runtime/ScopeUpdateScope;->updateScope(Lkotlin/jvm/functions/Function2;)V

    goto :goto_1a

    .end local v10    # "$dirty":I
    .restart local p6    # "$dirty":I
    :cond_22
    move/from16 v10, p6

    .end local p6    # "$dirty":I
    .restart local v10    # "$dirty":I
    :goto_1a
    return-void
.end method

.method static final DeviceSelectionButton$lambda$12(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Ljava/lang/String;Landroidx/compose/ui/Modifier;Landroidx/compose/ui/focus/FocusRequester;IILandroidx/compose/runtime/Composer;I)Lkotlin/Unit;
    .locals 10

    or-int/lit8 v0, p6, 0x1

    invoke-static {v0}, Landroidx/compose/runtime/RecomposeScopeImplKt;->updateChangedFlags(I)I

    move-result v8

    move-object v1, p0

    move-object v2, p1

    move-object v3, p2

    move-object v4, p3

    move-object v5, p4

    move-object v6, p5

    move/from16 v9, p7

    move-object/from16 v7, p8

    invoke-static/range {v1 .. v9}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Ljava/lang/String;Landroidx/compose/ui/Modifier;Landroidx/compose/ui/focus/FocusRequester;Landroidx/compose/runtime/Composer;II)V

    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method private static final DeviceSelectionButton$lambda$6(Landroidx/compose/runtime/State;)Z
    .locals 4
    .param p0, "$isFocused$delegate"    # Landroidx/compose/runtime/State;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroidx/compose/runtime/State<",
            "Ljava/lang/Boolean;",
            ">;)Z"
        }
    .end annotation

    .line 174
    const/4 v0, 0x0

    .local v0, "this_\\1":Ljava/lang/Object;
    const/4 v1, 0x0

    .local v1, "property\\1":Lkotlin/reflect/KProperty;
    move-object v2, p0

    .local v2, "$this$getValue\\1":Landroidx/compose/runtime/State;
    const/4 v3, 0x0

    .line 423
    .local v3, "$i$f$getValue\\1\\174":I
    invoke-interface {v2}, Landroidx/compose/runtime/State;->getValue()Ljava/lang/Object;

    move-result-object v0

    .end local v0    # "this_\\1":Ljava/lang/Object;
    .end local v1    # "property\\1":Lkotlin/reflect/KProperty;
    .end local v2    # "$this$getValue\\1":Landroidx/compose/runtime/State;
    .end local v3    # "$i$f$getValue\\1\\174":I
    check-cast v0, Ljava/lang/Boolean;

    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    .line 174
    return v0
.end method

.method private static final DeviceSelectionButton$lambda$7(Landroidx/compose/runtime/State;)F
    .locals 4
    .param p0, "$scale$delegate"    # Landroidx/compose/runtime/State;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroidx/compose/runtime/State<",
            "Ljava/lang/Float;",
            ">;)F"
        }
    .end annotation

    .line 176
    const/4 v0, 0x0

    .local v0, "this_\\1":Ljava/lang/Object;
    const/4 v1, 0x0

    .local v1, "property\\1":Lkotlin/reflect/KProperty;
    move-object v2, p0

    .local v2, "$this$getValue\\1":Landroidx/compose/runtime/State;
    const/4 v3, 0x0

    .line 424
    .local v3, "$i$f$getValue\\1\\176":I
    invoke-interface {v2}, Landroidx/compose/runtime/State;->getValue()Ljava/lang/Object;

    move-result-object v0

    .end local v0    # "this_\\1":Ljava/lang/Object;
    .end local v1    # "property\\1":Lkotlin/reflect/KProperty;
    .end local v2    # "$this$getValue\\1":Landroidx/compose/runtime/State;
    .end local v3    # "$i$f$getValue\\1\\176":I
    check-cast v0, Ljava/lang/Number;

    invoke-virtual {v0}, Ljava/lang/Number;->floatValue()F

    move-result v0

    .line 176
    return v0
.end method

.method private static final DeviceSelectionButton$lambda$8(Landroidx/compose/runtime/State;)J
    .locals 4
    .param p0, "$containerColor$delegate"    # Landroidx/compose/runtime/State;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroidx/compose/runtime/State<",
            "Landroidx/compose/ui/graphics/Color;",
            ">;)J"
        }
    .end annotation

    .line 181
    const/4 v0, 0x0

    .local v0, "this_\\1":Ljava/lang/Object;
    const/4 v1, 0x0

    .local v1, "property\\1":Lkotlin/reflect/KProperty;
    move-object v2, p0

    .local v2, "$this$getValue\\1":Landroidx/compose/runtime/State;
    const/4 v3, 0x0

    .line 425
    .local v3, "$i$f$getValue\\1\\181":I
    invoke-interface {v2}, Landroidx/compose/runtime/State;->getValue()Ljava/lang/Object;

    move-result-object v0

    .end local v0    # "this_\\1":Ljava/lang/Object;
    .end local v1    # "property\\1":Lkotlin/reflect/KProperty;
    .end local v2    # "$this$getValue\\1":Landroidx/compose/runtime/State;
    .end local v3    # "$i$f$getValue\\1\\181":I
    check-cast v0, Landroidx/compose/ui/graphics/Color;

    invoke-virtual {v0}, Landroidx/compose/ui/graphics/Color;->unbox-impl()J

    move-result-wide v0

    .line 181
    return-wide v0
.end method

.method private static final DeviceSelectionButton$lambda$9(Landroidx/compose/runtime/State;)J
    .locals 4
    .param p0, "$borderColor$delegate"    # Landroidx/compose/runtime/State;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroidx/compose/runtime/State<",
            "Landroidx/compose/ui/graphics/Color;",
            ">;)J"
        }
    .end annotation

    .line 186
    const/4 v0, 0x0

    .local v0, "this_\\1":Ljava/lang/Object;
    const/4 v1, 0x0

    .local v1, "property\\1":Lkotlin/reflect/KProperty;
    move-object v2, p0

    .local v2, "$this$getValue\\1":Landroidx/compose/runtime/State;
    const/4 v3, 0x0

    .line 426
    .local v3, "$i$f$getValue\\1\\186":I
    invoke-interface {v2}, Landroidx/compose/runtime/State;->getValue()Ljava/lang/Object;

    move-result-object v0

    .end local v0    # "this_\\1":Ljava/lang/Object;
    .end local v1    # "property\\1":Lkotlin/reflect/KProperty;
    .end local v2    # "$this$getValue\\1":Landroidx/compose/runtime/State;
    .end local v3    # "$i$f$getValue\\1\\186":I
    check-cast v0, Landroidx/compose/ui/graphics/Color;

    invoke-virtual {v0}, Landroidx/compose/ui/graphics/Color;->unbox-impl()J

    move-result-wide v0

    .line 186
    return-wide v0
.end method

.method public static final DeviceSetupScreen(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;ZLandroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;II)V
    .locals 115
    .param p0, "onSelectPhone"    # Lkotlin/jvm/functions/Function0;
    .param p1, "onSelectTv"    # Lkotlin/jvm/functions/Function0;
    .param p2, "overscan"    # Z
    .param p3, "modifier"    # Landroidx/compose/ui/Modifier;
    .param p4, "$composer"    # Landroidx/compose/runtime/Composer;
    .param p5, "$changed"    # I
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;",
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;Z",
            "Landroidx/compose/ui/Modifier;",
            "Landroidx/compose/runtime/Composer;",
            "II)V"
        }
    .end annotation

    move-object/from16 v1, p0

    move-object/from16 v9, p1

    move/from16 v10, p5

    const-string v0, "onSelectPhone"

    invoke-static {v1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onSelectTv"

    invoke-static {v9, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 65
    const v0, 0x240eea0d

    move-object/from16 v2, p4

    invoke-interface {v2, v0}, Landroidx/compose/runtime/Composer;->startRestartGroup(I)Landroidx/compose/runtime/Composer;

    move-result-object v11

    .end local p4    # "$composer":Landroidx/compose/runtime/Composer;
    .local v11, "$composer":Landroidx/compose/runtime/Composer;
    const-string v2, "C(DeviceSetupScreen)P(1,2,3)65@2784L29,67@2840L50,67@2819L71,71@2896L3028:DeviceSetupScreen.kt#u0yh0w"

    invoke-static {v11, v2}, Landroidx/compose/runtime/ComposerKt;->sourceInformation(Landroidx/compose/runtime/Composer;Ljava/lang/String;)V

    move/from16 v2, p5

    .local v2, "$dirty":I
    and-int/lit8 v3, v10, 0x6

    if-nez v3, :cond_1

    invoke-interface {v11, v1}, Landroidx/compose/runtime/Composer;->changedInstance(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_0

    const/4 v3, 0x4

    goto :goto_0

    :cond_0
    const/4 v3, 0x2

    :goto_0
    or-int/2addr v2, v3

    :cond_1
    and-int/lit8 v3, v10, 0x30

    if-nez v3, :cond_3

    invoke-interface {v11, v9}, Landroidx/compose/runtime/Composer;->changedInstance(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_2

    const/16 v3, 0x20

    goto :goto_1

    :cond_2
    const/16 v3, 0x10

    :goto_1
    or-int/2addr v2, v3

    :cond_3
    and-int/lit8 v3, p6, 0x4

    if-eqz v3, :cond_4

    or-int/lit16 v2, v2, 0x180

    move/from16 v6, p2

    goto :goto_3

    :cond_4
    and-int/lit16 v6, v10, 0x180

    if-nez v6, :cond_6

    move/from16 v6, p2

    invoke-interface {v11, v6}, Landroidx/compose/runtime/Composer;->changed(Z)Z

    move-result v7

    if-eqz v7, :cond_5

    const/16 v7, 0x100

    goto :goto_2

    :cond_5
    const/16 v7, 0x80

    :goto_2
    or-int/2addr v2, v7

    goto :goto_3

    :cond_6
    move/from16 v6, p2

    :goto_3
    and-int/lit8 v7, p6, 0x8

    if-eqz v7, :cond_7

    or-int/lit16 v2, v2, 0xc00

    move-object/from16 v8, p3

    goto :goto_5

    :cond_7
    and-int/lit16 v8, v10, 0xc00

    if-nez v8, :cond_9

    move-object/from16 v8, p3

    invoke-interface {v11, v8}, Landroidx/compose/runtime/Composer;->changed(Ljava/lang/Object;)Z

    move-result v12

    if-eqz v12, :cond_8

    const/16 v12, 0x800

    goto :goto_4

    :cond_8
    const/16 v12, 0x400

    :goto_4
    or-int/2addr v2, v12

    goto :goto_5

    :cond_9
    move-object/from16 v8, p3

    :goto_5
    move v12, v2

    .end local v2    # "$dirty":I
    .local v12, "$dirty":I
    and-int/lit16 v2, v12, 0x493

    const/16 v13, 0x492

    if-ne v2, v13, :cond_b

    invoke-interface {v11}, Landroidx/compose/runtime/Composer;->getSkipping()Z

    move-result v2

    if-nez v2, :cond_a

    goto :goto_6

    .line 59
    :cond_a
    invoke-interface {v11}, Landroidx/compose/runtime/Composer;->skipToGroupEnd()V

    move v3, v6

    move-object v4, v8

    goto/16 :goto_11

    .line 65
    :cond_b
    :goto_6
    if-eqz v3, :cond_c

    .line 63
    const/4 v2, 0x1

    move v13, v2

    .end local p2    # "overscan":Z
    .local v2, "overscan":Z
    goto :goto_7

    .line 65
    .end local v2    # "overscan":Z
    .restart local p2    # "overscan":Z
    :cond_c
    move v13, v6

    .line 63
    .end local p2    # "overscan":Z
    .local v13, "overscan":Z
    :goto_7
    if-eqz v7, :cond_d

    .line 64
    sget-object v2, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v2, Landroidx/compose/ui/Modifier;

    move-object v14, v2

    .end local p3    # "modifier":Landroidx/compose/ui/Modifier;
    .local v2, "modifier":Landroidx/compose/ui/Modifier;
    goto :goto_8

    .line 63
    .end local v2    # "modifier":Landroidx/compose/ui/Modifier;
    .restart local p3    # "modifier":Landroidx/compose/ui/Modifier;
    :cond_d
    move-object v14, v8

    .line 64
    .end local p3    # "modifier":Landroidx/compose/ui/Modifier;
    .local v14, "modifier":Landroidx/compose/ui/Modifier;
    :goto_8
    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->isTraceInProgress()Z

    move-result v2

    if-eqz v2, :cond_e

    const/4 v2, -0x1

    const-string v3, "com.example.localcast.ui.common.DeviceSetupScreen (DeviceSetupScreen.kt:64)"

    invoke-static {v0, v12, v2, v3}, Landroidx/compose/runtime/ComposerKt;->traceEventStart(IIILjava/lang/String;)V

    .line 66
    :cond_e
    const v0, 0x5bfcb2ea

    const-string v2, "CC(remember):DeviceSetupScreen.kt#9igjgp"

    invoke-static {v11, v0, v2}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    const/4 v0, 0x0

    .local v0, "invalid\\1":Z
    move-object v3, v11

    .local v3, "$this$cache\\1":Landroidx/compose/runtime/Composer;
    const/4 v6, 0x0

    .line 239
    .local v6, "$i$f$cache\\1\\66":I
    invoke-interface {v3}, Landroidx/compose/runtime/Composer;->rememberedValue()Ljava/lang/Object;

    move-result-object v7

    .local v7, "it\\1":Ljava/lang/Object;
    const/4 v8, 0x0

    .line 240
    .local v8, "$i$a$-let-ComposerKt$cache$1\\2\\239\\1":I
    sget-object v15, Landroidx/compose/runtime/Composer;->Companion:Landroidx/compose/runtime/Composer$Companion;

    invoke-virtual {v15}, Landroidx/compose/runtime/Composer$Companion;->getEmpty()Ljava/lang/Object;

    move-result-object v15

    if-ne v7, v15, :cond_f

    .line 241
    const/4 v15, 0x0

    .line 66
    .local v15, "$i$a$-cache-DeviceSetupScreenKt$DeviceSetupScreen$phoneFocusRequester$1\\3\\241\\0":I
    new-instance v16, Landroidx/compose/ui/focus/FocusRequester;

    invoke-direct/range {v16 .. v16}, Landroidx/compose/ui/focus/FocusRequester;-><init>()V

    .line 241
    .end local v15    # "$i$a$-cache-DeviceSetupScreenKt$DeviceSetupScreen$phoneFocusRequester$1\\3\\241\\0":I
    move-object/from16 v15, v16

    .line 242
    .local v15, "value\\2":Ljava/lang/Object;
    invoke-interface {v3, v15}, Landroidx/compose/runtime/Composer;->updateRememberedValue(Ljava/lang/Object;)V

    .line 243
    nop

    .end local v15    # "value\\2":Ljava/lang/Object;
    goto :goto_9

    .line 244
    :cond_f
    move-object v15, v7

    .line 240
    :goto_9
    nop

    .line 239
    .end local v7    # "it\\1":Ljava/lang/Object;
    .end local v8    # "$i$a$-let-ComposerKt$cache$1\\2\\239\\1":I
    nop

    .line 66
    .end local v0    # "invalid\\1":Z
    .end local v3    # "$this$cache\\1":Landroidx/compose/runtime/Composer;
    .end local v6    # "$i$f$cache\\1\\66":I
    move-object v0, v15

    check-cast v0, Landroidx/compose/ui/focus/FocusRequester;

    .local v0, "phoneFocusRequester":Landroidx/compose/ui/focus/FocusRequester;
    invoke-static {v11}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 68
    sget-object v3, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    const v6, 0x5bfcb9ff

    invoke-static {v11, v6, v2}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    const/4 v2, 0x0

    .local v2, "invalid\\4":Z
    move-object v6, v11

    .local v6, "$this$cache\\4":Landroidx/compose/runtime/Composer;
    const/4 v7, 0x0

    .line 245
    .local v7, "$i$f$cache\\4\\68":I
    invoke-interface {v6}, Landroidx/compose/runtime/Composer;->rememberedValue()Ljava/lang/Object;

    move-result-object v8

    .local v8, "it\\4":Ljava/lang/Object;
    const/4 v15, 0x0

    .line 246
    .local v15, "$i$a$-let-ComposerKt$cache$1\\5\\245\\4":I
    sget-object v16, Landroidx/compose/runtime/Composer;->Companion:Landroidx/compose/runtime/Composer$Companion;

    const/16 p4, 0x2

    invoke-virtual/range {v16 .. v16}, Landroidx/compose/runtime/Composer$Companion;->getEmpty()Ljava/lang/Object;

    move-result-object v4

    const/4 v9, 0x0

    if-ne v8, v4, :cond_10

    .line 247
    const/4 v4, 0x0

    .line 68
    .local v4, "$i$a$-cache-DeviceSetupScreenKt$DeviceSetupScreen$1\\6\\247\\0":I
    const/16 v16, 0x10

    new-instance v5, Lcom/example/localcast/ui/common/DeviceSetupScreenKt$DeviceSetupScreen$1$1;

    invoke-direct {v5, v0, v9}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt$DeviceSetupScreen$1$1;-><init>(Landroidx/compose/ui/focus/FocusRequester;Lkotlin/coroutines/Continuation;)V

    check-cast v5, Lkotlin/jvm/functions/Function2;

    .line 247
    .end local v4    # "$i$a$-cache-DeviceSetupScreenKt$DeviceSetupScreen$1\\6\\247\\0":I
    nop

    .line 248
    .local v5, "value\\5":Ljava/lang/Object;
    invoke-interface {v6, v5}, Landroidx/compose/runtime/Composer;->updateRememberedValue(Ljava/lang/Object;)V

    .line 249
    nop

    .end local v5    # "value\\5":Ljava/lang/Object;
    goto :goto_a

    .line 250
    :cond_10
    const/16 v16, 0x10

    move-object v5, v8

    .line 246
    :goto_a
    nop

    .line 245
    .end local v8    # "it\\4":Ljava/lang/Object;
    .end local v15    # "$i$a$-let-ComposerKt$cache$1\\5\\245\\4":I
    nop

    .line 68
    .end local v2    # "invalid\\4":Z
    .end local v6    # "$this$cache\\4":Landroidx/compose/runtime/Composer;
    .end local v7    # "$i$f$cache\\4\\68":I
    check-cast v5, Lkotlin/jvm/functions/Function2;

    invoke-static {v11}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    const/4 v15, 0x6

    invoke-static {v3, v5, v11, v15}, Landroidx/compose/runtime/EffectsKt;->LaunchedEffect(Ljava/lang/Object;Lkotlin/jvm/functions/Function2;Landroidx/compose/runtime/Composer;I)V

    .line 73
    nop

    .line 74
    const/4 v2, 0x0

    const/4 v3, 0x1

    invoke-static {v14, v2, v3, v9}, Landroidx/compose/foundation/layout/SizeKt;->fillMaxSize$default(Landroidx/compose/ui/Modifier;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v17

    .line 76
    sget-object v18, Landroidx/compose/ui/graphics/Brush;->Companion:Landroidx/compose/ui/graphics/Brush$Companion;

    .line 78
    const/4 v4, 0x3

    new-array v4, v4, [Landroidx/compose/ui/graphics/Color;

    const-wide v5, 0xff0b132bL

    invoke-static {v5, v6}, Landroidx/compose/ui/graphics/ColorKt;->Color(J)J

    move-result-wide v5

    invoke-static {v5, v6}, Landroidx/compose/ui/graphics/Color;->box-impl(J)Landroidx/compose/ui/graphics/Color;

    move-result-object v5

    const/4 v6, 0x0

    aput-object v5, v4, v6

    .line 79
    const-wide v7, 0xff090d1aL    # 2.113999814E-314

    invoke-static {v7, v8}, Landroidx/compose/ui/graphics/ColorKt;->Color(J)J

    move-result-wide v7

    invoke-static {v7, v8}, Landroidx/compose/ui/graphics/Color;->box-impl(J)Landroidx/compose/ui/graphics/Color;

    move-result-object v5

    aput-object v5, v4, v3

    .line 78
    nop

    .line 80
    const-wide v7, 0xff050811L

    invoke-static {v7, v8}, Landroidx/compose/ui/graphics/ColorKt;->Color(J)J

    move-result-wide v7

    invoke-static {v7, v8}, Landroidx/compose/ui/graphics/Color;->box-impl(J)Landroidx/compose/ui/graphics/Color;

    move-result-object v5

    const/4 v8, 0x2

    aput-object v5, v4, v8

    .line 78
    nop

    .line 77
    invoke-static {v4}, Lkotlin/collections/CollectionsKt;->listOf([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v19

    .line 76
    const/16 v23, 0xe

    const/16 v24, 0x0

    const/16 v20, 0x0

    const/16 v21, 0x0

    const/16 v22, 0x0

    invoke-static/range {v18 .. v24}, Landroidx/compose/ui/graphics/Brush$Companion;->verticalGradient-8A-3gB4$default(Landroidx/compose/ui/graphics/Brush$Companion;Ljava/util/List;FFIILjava/lang/Object;)Landroidx/compose/ui/graphics/Brush;

    move-result-object v18

    .line 75
    const/16 v21, 0x6

    const/16 v22, 0x0

    const/16 v19, 0x0

    invoke-static/range {v17 .. v22}, Landroidx/compose/foundation/BackgroundKt;->background$default(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Brush;Landroidx/compose/ui/graphics/Shape;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v4

    .line 84
    invoke-static {v4, v13}, Lcom/example/localcast/ui/tv/TvScreensKt;->tvSafePadding(Landroidx/compose/ui/Modifier;Z)Landroidx/compose/ui/Modifier;

    move-result-object v4

    .line 85
    sget-object v5, Landroidx/compose/ui/Alignment;->Companion:Landroidx/compose/ui/Alignment$Companion;

    invoke-virtual {v5}, Landroidx/compose/ui/Alignment$Companion;->getCenter()Landroidx/compose/ui/Alignment;

    move-result-object v5

    .line 72
    move-object v7, v11

    .local v7, "$composer\\7":Landroidx/compose/runtime/Composer;
    const/16 v8, 0x30

    move/from16 v17, v8

    .local v4, "modifier\\7":Landroidx/compose/ui/Modifier;
    .local v5, "contentAlignment\\7":Landroidx/compose/ui/Alignment;
    .local v17, "$changed\\7":I
    const/16 v18, 0x0

    .line 251
    .local v18, "$i$f$Box\\7\\72":I
    const v8, 0x2bb5b5d7

    move/from16 p2, v15

    const-string v15, "CC(Box)P(2,1,3)72@3384L130:Box.kt#2w3rfo"

    invoke-static {v7, v8, v15}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 252
    const/4 v15, 0x0

    .line 255
    .local v15, "propagateMinConstraints\\7":Z
    invoke-static {v5, v15}, Landroidx/compose/foundation/layout/BoxKt;->maybeCachedBoxMeasurePolicy(Landroidx/compose/ui/Alignment;Z)Landroidx/compose/ui/layout/MeasurePolicy;

    move-result-object v8

    .local v8, "measurePolicy\\7":Landroidx/compose/ui/layout/MeasurePolicy;
    shl-int/lit8 v19, v17, 0x3

    and-int/lit8 v19, v19, 0x70

    .line 256
    nop

    .local v19, "$changed\\8":I
    const/16 v20, 0x0

    .line 257
    .local v20, "$i$f$Layout\\8\\256":I
    const v2, -0x4ee9b9da

    const-string v3, "CC(Layout)P(!1,2)78@3182L23,81@3333L411:Layout.kt#80mrfh"

    invoke-static {v7, v2, v3}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 258
    invoke-static {v7, v6}, Landroidx/compose/runtime/ComposablesKt;->getCurrentCompositeKeyHash(Landroidx/compose/runtime/Composer;I)I

    move-result v21

    .line 259
    .local v21, "compositeKeyHash\\8":I
    invoke-interface {v7}, Landroidx/compose/runtime/Composer;->getCurrentCompositionLocalMap()Landroidx/compose/runtime/CompositionLocalMap;

    move-result-object v6

    .line 260
    .local v6, "localMap\\8":Landroidx/compose/runtime/CompositionLocalMap;
    invoke-static {v7, v4}, Landroidx/compose/ui/ComposedModifierKt;->materializeModifier(Landroidx/compose/runtime/Composer;Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;

    move-result-object v2

    .line 262
    .local v2, "materialized\\8":Landroidx/compose/ui/Modifier;
    sget-object v24, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual/range {v24 .. v24}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getConstructor()Lkotlin/jvm/functions/Function0;

    move-result-object v24

    shl-int/lit8 v9, v19, 0x6

    and-int/lit16 v9, v9, 0x380

    or-int/lit8 v9, v9, 0x6

    .line 261
    nop

    .local v9, "$changed\\9":I
    move-object/from16 v25, v24

    .local v25, "factory\\9":Lkotlin/jvm/functions/Function0;
    const/16 v24, 0x0

    .line 263
    .local v24, "$i$f$ReusableComposeNode\\9\\261":I
    move-object/from16 v26, v0

    .end local v0    # "phoneFocusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v26, "phoneFocusRequester":Landroidx/compose/ui/focus/FocusRequester;
    const v0, -0x2942ffcf

    const-string v1, "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp"

    invoke-static {v7, v0, v1}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 264
    invoke-interface {v7}, Landroidx/compose/runtime/Composer;->getApplier()Landroidx/compose/runtime/Applier;

    move-result-object v0

    instance-of v0, v0, Landroidx/compose/runtime/Applier;

    if-nez v0, :cond_11

    invoke-static {}, Landroidx/compose/runtime/ComposablesKt;->invalidApplier()V

    .line 265
    :cond_11
    invoke-interface {v7}, Landroidx/compose/runtime/Composer;->startReusableNode()V

    .line 266
    invoke-interface {v7}, Landroidx/compose/runtime/Composer;->getInserting()Z

    move-result v0

    if-eqz v0, :cond_12

    .line 267
    move-object/from16 v0, v25

    .end local v25    # "factory\\9":Lkotlin/jvm/functions/Function0;
    .local v0, "factory\\9":Lkotlin/jvm/functions/Function0;
    invoke-interface {v7, v0}, Landroidx/compose/runtime/Composer;->createNode(Lkotlin/jvm/functions/Function0;)V

    goto :goto_b

    .line 269
    .end local v0    # "factory\\9":Lkotlin/jvm/functions/Function0;
    .restart local v25    # "factory\\9":Lkotlin/jvm/functions/Function0;
    :cond_12
    move-object/from16 v0, v25

    .end local v25    # "factory\\9":Lkotlin/jvm/functions/Function0;
    .restart local v0    # "factory\\9":Lkotlin/jvm/functions/Function0;
    invoke-interface {v7}, Landroidx/compose/runtime/Composer;->useNode()V

    .line 271
    :goto_b
    move-object/from16 v25, v0

    .end local v0    # "factory\\9":Lkotlin/jvm/functions/Function0;
    .restart local v25    # "factory\\9":Lkotlin/jvm/functions/Function0;
    invoke-static {v7}, Landroidx/compose/runtime/Updater;->constructor-impl(Landroidx/compose/runtime/Composer;)Landroidx/compose/runtime/Composer;

    move-result-object v0

    .local v0, "$this$Layout_u24lambda_u240\\10":Landroidx/compose/runtime/Composer;
    const/16 v28, 0x0

    .line 272
    .local v28, "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\10\\271\\8":I
    sget-object v29, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    move-object/from16 v30, v4

    .end local v4    # "modifier\\7":Landroidx/compose/ui/Modifier;
    .local v30, "modifier\\7":Landroidx/compose/ui/Modifier;
    invoke-virtual/range {v29 .. v29}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetMeasurePolicy()Lkotlin/jvm/functions/Function2;

    move-result-object v4

    invoke-static {v0, v8, v4}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 273
    sget-object v4, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v4}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetResolvedCompositionLocals()Lkotlin/jvm/functions/Function2;

    move-result-object v4

    invoke-static {v0, v6, v4}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 275
    sget-object v4, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v4}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetCompositeKeyHash()Lkotlin/jvm/functions/Function2;

    move-result-object v4

    .local v4, "block\\11":Lkotlin/jvm/functions/Function2;
    const/16 v29, 0x0

    .line 276
    .local v29, "$i$f$set-impl\\11\\275":I
    move-object/from16 v31, v0

    .local v31, "$this$set_impl_u24lambda_u240\\11":Landroidx/compose/runtime/Composer;
    const/16 v32, 0x0

    .line 277
    .local v32, "$i$a$-with-Updater$set$1\\12\\276\\11":I
    invoke-interface/range {v31 .. v31}, Landroidx/compose/runtime/Composer;->getInserting()Z

    move-result v33

    if-nez v33, :cond_14

    move-object/from16 v33, v5

    .end local v5    # "contentAlignment\\7":Landroidx/compose/ui/Alignment;
    .local v33, "contentAlignment\\7":Landroidx/compose/ui/Alignment;
    invoke-interface/range {v31 .. v31}, Landroidx/compose/runtime/Composer;->rememberedValue()Ljava/lang/Object;

    move-result-object v5

    move-object/from16 v34, v6

    .end local v6    # "localMap\\8":Landroidx/compose/runtime/CompositionLocalMap;
    .local v34, "localMap\\8":Landroidx/compose/runtime/CompositionLocalMap;
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    invoke-static {v5, v6}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v5

    if-nez v5, :cond_13

    goto :goto_c

    :cond_13
    move-object/from16 v6, v31

    goto :goto_d

    .end local v33    # "contentAlignment\\7":Landroidx/compose/ui/Alignment;
    .end local v34    # "localMap\\8":Landroidx/compose/runtime/CompositionLocalMap;
    .restart local v5    # "contentAlignment\\7":Landroidx/compose/ui/Alignment;
    .restart local v6    # "localMap\\8":Landroidx/compose/runtime/CompositionLocalMap;
    :cond_14
    move-object/from16 v33, v5

    move-object/from16 v34, v6

    .line 278
    .end local v5    # "contentAlignment\\7":Landroidx/compose/ui/Alignment;
    .end local v6    # "localMap\\8":Landroidx/compose/runtime/CompositionLocalMap;
    .restart local v33    # "contentAlignment\\7":Landroidx/compose/ui/Alignment;
    .restart local v34    # "localMap\\8":Landroidx/compose/runtime/CompositionLocalMap;
    :goto_c
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    move-object/from16 v6, v31

    .end local v31    # "$this$set_impl_u24lambda_u240\\11":Landroidx/compose/runtime/Composer;
    .local v6, "$this$set_impl_u24lambda_u240\\11":Landroidx/compose/runtime/Composer;
    invoke-interface {v6, v5}, Landroidx/compose/runtime/Composer;->updateRememberedValue(Ljava/lang/Object;)V

    .line 279
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v5

    invoke-interface {v0, v5, v4}, Landroidx/compose/runtime/Composer;->apply(Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 281
    :goto_d
    nop

    .line 276
    .end local v6    # "$this$set_impl_u24lambda_u240\\11":Landroidx/compose/runtime/Composer;
    .end local v32    # "$i$a$-with-Updater$set$1\\12\\276\\11":I
    nop

    .line 281
    nop

    .line 282
    .end local v4    # "block\\11":Lkotlin/jvm/functions/Function2;
    .end local v29    # "$i$f$set-impl\\11\\275":I
    sget-object v4, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v4}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetModifier()Lkotlin/jvm/functions/Function2;

    move-result-object v4

    invoke-static {v0, v2, v4}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 283
    nop

    .line 271
    .end local v0    # "$this$Layout_u24lambda_u240\\10":Landroidx/compose/runtime/Composer;
    .end local v28    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\10\\271\\8":I
    nop

    .line 284
    shr-int/lit8 v0, v9, 0x6

    and-int/lit8 v28, v0, 0xe

    .local v28, "$changed\\13":I
    move-object v0, v7

    .local v0, "$composer\\13":Landroidx/compose/runtime/Composer;
    const/16 v29, 0x0

    .line 285
    .local v29, "$i$a$-Layout-BoxKt$Box$1\\13\\284\\7":I
    const v4, -0x7ff519f7    # -1.000876E-39f

    const-string v5, "C73@3429L9:Box.kt#2w3rfo"

    invoke-static {v0, v4, v5}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    sget-object v4, Landroidx/compose/foundation/layout/BoxScopeInstance;->INSTANCE:Landroidx/compose/foundation/layout/BoxScopeInstance;

    shr-int/lit8 v5, v17, 0x6

    and-int/lit8 v5, v5, 0x70

    or-int/lit8 v31, v5, 0x6

    .local v31, "$changed\\14":I
    check-cast v4, Landroidx/compose/foundation/layout/BoxScope;

    .local v4, "$this$DeviceSetupScreen_u24lambda_u243\\14":Landroidx/compose/foundation/layout/BoxScope;
    move-object/from16 v32, v4

    .end local v4    # "$this$DeviceSetupScreen_u24lambda_u243\\14":Landroidx/compose/foundation/layout/BoxScope;
    .local v32, "$this$DeviceSetupScreen_u24lambda_u243\\14":Landroidx/compose/foundation/layout/BoxScope;
    move-object v4, v0

    .local v4, "$composer\\14":Landroidx/compose/runtime/Composer;
    const/16 v35, 0x0

    .line 87
    .local v35, "$i$a$-Box-DeviceSetupScreenKt$DeviceSetupScreen$2\\14\\285\\0":I
    const v5, 0x2ccaa63c

    const-string v6, "C86@3338L2580:DeviceSetupScreen.kt#u0yh0w"

    invoke-static {v4, v5, v6}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 88
    sget-object v5, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v5, Landroidx/compose/ui/Modifier;

    .line 89
    const/16 v6, 0x1e0

    .local v6, "$this$dp\\15":I
    const/16 v36, 0x0

    .line 286
    .local v36, "$i$f$getDp\\15\\89":I
    move-object/from16 v37, v0

    .end local v0    # "$composer\\13":Landroidx/compose/runtime/Composer;
    .local v37, "$composer\\13":Landroidx/compose/runtime/Composer;
    int-to-float v0, v6

    invoke-static {v0}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v0

    .line 89
    .end local v6    # "$this$dp\\15":I
    .end local v36    # "$i$f$getDp\\15\\89":I
    move-object/from16 v36, v2

    move-object/from16 v38, v4

    const/4 v2, 0x1

    const/4 v4, 0x0

    const/4 v6, 0x0

    .end local v2    # "materialized\\8":Landroidx/compose/ui/Modifier;
    .end local v4    # "$composer\\14":Landroidx/compose/runtime/Composer;
    .local v36, "materialized\\8":Landroidx/compose/ui/Modifier;
    .local v38, "$composer\\14":Landroidx/compose/runtime/Composer;
    invoke-static {v5, v6, v0, v2, v4}, Landroidx/compose/foundation/layout/SizeKt;->widthIn-VpY3zN4$default(Landroidx/compose/ui/Modifier;FFILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v0

    .line 90
    invoke-static {v0, v6, v2, v4}, Landroidx/compose/foundation/layout/SizeKt;->fillMaxWidth$default(Landroidx/compose/ui/Modifier;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v0

    .line 91
    invoke-static {v0}, Landroidx/compose/foundation/layout/WindowInsetsPadding_androidKt;->statusBarsPadding(Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;

    move-result-object v0

    .line 92
    const/16 v2, 0x18

    .local v2, "$this$dp\\16":I
    const/4 v4, 0x0

    .line 287
    .local v4, "$i$f$getDp\\16\\92":I
    int-to-float v5, v2

    invoke-static {v5}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v2

    .line 92
    .end local v2    # "$this$dp\\16":I
    .end local v4    # "$i$f$getDp\\16\\92":I
    const/16 v4, 0x18

    .local v4, "$this$dp\\17":I
    const/4 v5, 0x0

    .line 287
    .local v5, "$i$f$getDp\\17\\92":I
    int-to-float v6, v4

    invoke-static {v6}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v4

    .line 92
    .end local v4    # "$this$dp\\17":I
    .end local v5    # "$i$f$getDp\\17\\92":I
    invoke-static {v0, v2, v4}, Landroidx/compose/foundation/layout/PaddingKt;->padding-VpY3zN4(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;

    move-result-object v0

    .line 93
    sget-object v2, Landroidx/compose/ui/Alignment;->Companion:Landroidx/compose/ui/Alignment$Companion;

    invoke-virtual {v2}, Landroidx/compose/ui/Alignment$Companion;->getCenterHorizontally()Landroidx/compose/ui/Alignment$Horizontal;

    move-result-object v2

    .line 94
    sget-object v4, Landroidx/compose/foundation/layout/Arrangement;->INSTANCE:Landroidx/compose/foundation/layout/Arrangement;

    invoke-virtual {v4}, Landroidx/compose/foundation/layout/Arrangement;->getCenter()Landroidx/compose/foundation/layout/Arrangement$HorizontalOrVertical;

    move-result-object v4

    .line 92
    nop

    .line 94
    check-cast v4, Landroidx/compose/foundation/layout/Arrangement$Vertical;

    .line 93
    nop

    .line 87
    nop

    .local v0, "modifier\\18":Landroidx/compose/ui/Modifier;
    .local v4, "verticalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Vertical;
    const/16 v5, 0x1b0

    move/from16 v39, v5

    .local v2, "horizontalAlignment\\18":Landroidx/compose/ui/Alignment$Horizontal;
    .local v39, "$changed\\18":I
    move-object/from16 v5, v38

    .local v5, "$composer\\18":Landroidx/compose/runtime/Composer;
    const/16 v40, 0x0

    .line 288
    .local v40, "$i$f$Column\\18\\87":I
    const v6, -0x1cd0f17e

    move-object/from16 v41, v7

    .end local v7    # "$composer\\7":Landroidx/compose/runtime/Composer;
    .local v41, "$composer\\7":Landroidx/compose/runtime/Composer;
    const-string v7, "CC(Column)P(2,3,1)85@4251L61,86@4317L133:Column.kt#2w3rfo"

    invoke-static {v5, v6, v7}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 289
    shr-int/lit8 v6, v39, 0x3

    and-int/lit8 v6, v6, 0xe

    shr-int/lit8 v7, v39, 0x3

    and-int/lit8 v7, v7, 0x70

    or-int/2addr v6, v7

    invoke-static {v4, v2, v5, v6}, Landroidx/compose/foundation/layout/ColumnKt;->columnMeasurePolicy(Landroidx/compose/foundation/layout/Arrangement$Vertical;Landroidx/compose/ui/Alignment$Horizontal;Landroidx/compose/runtime/Composer;I)Landroidx/compose/ui/layout/MeasurePolicy;

    move-result-object v6

    .local v6, "measurePolicy\\18":Landroidx/compose/ui/layout/MeasurePolicy;
    shl-int/lit8 v7, v39, 0x3

    and-int/lit8 v7, v7, 0x70

    .line 290
    move/from16 v42, v7

    .local v42, "$changed\\19":I
    const/16 v43, 0x0

    .line 291
    .local v43, "$i$f$Layout\\19\\290":I
    const v7, -0x4ee9b9da

    invoke-static {v5, v7, v3}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 292
    const/4 v3, 0x0

    invoke-static {v5, v3}, Landroidx/compose/runtime/ComposablesKt;->getCurrentCompositeKeyHash(Landroidx/compose/runtime/Composer;I)I

    move-result v23

    .line 293
    .local v23, "compositeKeyHash\\19":I
    invoke-interface {v5}, Landroidx/compose/runtime/Composer;->getCurrentCompositionLocalMap()Landroidx/compose/runtime/CompositionLocalMap;

    move-result-object v3

    .line 294
    .local v3, "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    invoke-static {v5, v0}, Landroidx/compose/ui/ComposedModifierKt;->materializeModifier(Landroidx/compose/runtime/Composer;Landroidx/compose/ui/Modifier;)Landroidx/compose/ui/Modifier;

    move-result-object v7

    .line 296
    .local v7, "materialized\\19":Landroidx/compose/ui/Modifier;
    sget-object v44, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual/range {v44 .. v44}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getConstructor()Lkotlin/jvm/functions/Function0;

    move-result-object v44

    move-object/from16 v45, v0

    .end local v0    # "modifier\\18":Landroidx/compose/ui/Modifier;
    .local v45, "modifier\\18":Landroidx/compose/ui/Modifier;
    shl-int/lit8 v0, v42, 0x6

    and-int/lit16 v0, v0, 0x380

    or-int/lit8 v0, v0, 0x6

    .line 295
    move/from16 v46, v0

    .local v46, "$changed\\20":I
    move-object/from16 v0, v44

    .local v0, "factory\\20":Lkotlin/jvm/functions/Function0;
    const/16 v44, 0x0

    .line 297
    .local v44, "$i$f$ReusableComposeNode\\20\\295":I
    move-object/from16 v47, v2

    const v2, -0x2942ffcf

    .end local v2    # "horizontalAlignment\\18":Landroidx/compose/ui/Alignment$Horizontal;
    .local v47, "horizontalAlignment\\18":Landroidx/compose/ui/Alignment$Horizontal;
    invoke-static {v5, v2, v1}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    .line 298
    invoke-interface {v5}, Landroidx/compose/runtime/Composer;->getApplier()Landroidx/compose/runtime/Applier;

    move-result-object v1

    instance-of v1, v1, Landroidx/compose/runtime/Applier;

    if-nez v1, :cond_15

    invoke-static {}, Landroidx/compose/runtime/ComposablesKt;->invalidApplier()V

    .line 299
    :cond_15
    invoke-interface {v5}, Landroidx/compose/runtime/Composer;->startReusableNode()V

    .line 300
    invoke-interface {v5}, Landroidx/compose/runtime/Composer;->getInserting()Z

    move-result v1

    if-eqz v1, :cond_16

    .line 301
    invoke-interface {v5, v0}, Landroidx/compose/runtime/Composer;->createNode(Lkotlin/jvm/functions/Function0;)V

    goto :goto_e

    .line 303
    :cond_16
    invoke-interface {v5}, Landroidx/compose/runtime/Composer;->useNode()V

    .line 305
    :goto_e
    invoke-static {v5}, Landroidx/compose/runtime/Updater;->constructor-impl(Landroidx/compose/runtime/Composer;)Landroidx/compose/runtime/Composer;

    move-result-object v1

    .local v1, "$this$Layout_u24lambda_u240\\21":Landroidx/compose/runtime/Composer;
    const/4 v2, 0x0

    .line 306
    .local v2, "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\305\\19":I
    sget-object v27, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    move-object/from16 v48, v0

    .end local v0    # "factory\\20":Lkotlin/jvm/functions/Function0;
    .local v48, "factory\\20":Lkotlin/jvm/functions/Function0;
    invoke-virtual/range {v27 .. v27}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetMeasurePolicy()Lkotlin/jvm/functions/Function2;

    move-result-object v0

    invoke-static {v1, v6, v0}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 307
    sget-object v0, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v0}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetResolvedCompositionLocals()Lkotlin/jvm/functions/Function2;

    move-result-object v0

    invoke-static {v1, v3, v0}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 309
    sget-object v0, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v0}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetCompositeKeyHash()Lkotlin/jvm/functions/Function2;

    move-result-object v0

    .local v0, "block\\22":Lkotlin/jvm/functions/Function2;
    const/16 v27, 0x0

    .line 310
    .local v27, "$i$f$set-impl\\22\\309":I
    move-object/from16 v49, v1

    .local v49, "$this$set_impl_u24lambda_u240\\22":Landroidx/compose/runtime/Composer;
    const/16 v50, 0x0

    .line 311
    .local v50, "$i$a$-with-Updater$set$1\\23\\310\\22":I
    invoke-interface/range {v49 .. v49}, Landroidx/compose/runtime/Composer;->getInserting()Z

    move-result v51

    if-nez v51, :cond_18

    move/from16 v51, v2

    .end local v2    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\305\\19":I
    .local v51, "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\305\\19":I
    invoke-interface/range {v49 .. v49}, Landroidx/compose/runtime/Composer;->rememberedValue()Ljava/lang/Object;

    move-result-object v2

    move-object/from16 v52, v3

    .end local v3    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .local v52, "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    invoke-static/range {v23 .. v23}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    invoke-static {v2, v3}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_17

    goto :goto_f

    :cond_17
    move-object/from16 v3, v49

    goto :goto_10

    .end local v51    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\305\\19":I
    .end local v52    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .restart local v2    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\305\\19":I
    .restart local v3    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    :cond_18
    move/from16 v51, v2

    move-object/from16 v52, v3

    .line 312
    .end local v2    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\305\\19":I
    .end local v3    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .restart local v51    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\305\\19":I
    .restart local v52    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    :goto_f
    invoke-static/range {v23 .. v23}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    move-object/from16 v3, v49

    .end local v49    # "$this$set_impl_u24lambda_u240\\22":Landroidx/compose/runtime/Composer;
    .local v3, "$this$set_impl_u24lambda_u240\\22":Landroidx/compose/runtime/Composer;
    invoke-interface {v3, v2}, Landroidx/compose/runtime/Composer;->updateRememberedValue(Ljava/lang/Object;)V

    .line 313
    invoke-static/range {v23 .. v23}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v2

    invoke-interface {v1, v2, v0}, Landroidx/compose/runtime/Composer;->apply(Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 315
    :goto_10
    nop

    .line 310
    .end local v3    # "$this$set_impl_u24lambda_u240\\22":Landroidx/compose/runtime/Composer;
    .end local v50    # "$i$a$-with-Updater$set$1\\23\\310\\22":I
    nop

    .line 315
    nop

    .line 316
    .end local v0    # "block\\22":Lkotlin/jvm/functions/Function2;
    .end local v27    # "$i$f$set-impl\\22\\309":I
    sget-object v0, Landroidx/compose/ui/node/ComposeUiNode;->Companion:Landroidx/compose/ui/node/ComposeUiNode$Companion;

    invoke-virtual {v0}, Landroidx/compose/ui/node/ComposeUiNode$Companion;->getSetModifier()Lkotlin/jvm/functions/Function2;

    move-result-object v0

    invoke-static {v1, v7, v0}, Landroidx/compose/runtime/Updater;->set-impl(Landroidx/compose/runtime/Composer;Ljava/lang/Object;Lkotlin/jvm/functions/Function2;)V

    .line 317
    nop

    .line 305
    .end local v1    # "$this$Layout_u24lambda_u240\\21":Landroidx/compose/runtime/Composer;
    .end local v51    # "$i$a$-ReusableComposeNode-LayoutKt$Layout$1\\21\\305\\19":I
    nop

    .line 318
    shr-int/lit8 v0, v46, 0x6

    and-int/lit8 v27, v0, 0xe

    .local v27, "$changed\\24":I
    move-object v0, v5

    .local v0, "$composer\\24":Landroidx/compose/runtime/Composer;
    const/16 v49, 0x0

    .line 319
    .local v49, "$i$a$-Layout-ColumnKt$Column$1\\24\\318\\18":I
    const v1, -0x16f088b9

    const-string v2, "C87@4365L9:Column.kt#2w3rfo"

    invoke-static {v0, v1, v2}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    sget-object v1, Landroidx/compose/foundation/layout/ColumnScopeInstance;->INSTANCE:Landroidx/compose/foundation/layout/ColumnScopeInstance;

    shr-int/lit8 v2, v39, 0x6

    and-int/lit8 v2, v2, 0x70

    or-int/lit8 v50, v2, 0x6

    .local v50, "$changed\\25":I
    move-object/from16 v53, v1

    check-cast v53, Landroidx/compose/foundation/layout/ColumnScope;

    .local v53, "$this$DeviceSetupScreen_u24lambda_u243_u24lambda_u242\\25":Landroidx/compose/foundation/layout/ColumnScope;
    move-object v1, v0

    .local v1, "$composer\\25":Landroidx/compose/runtime/Composer;
    const/16 v51, 0x0

    .line 96
    .local v51, "$i$a$-Column-DeviceSetupScreenKt$DeviceSetupScreen$2$1\\25\\319\\14":I
    const v2, -0x4706a9ef

    const-string v3, "C95@3691L40,100@3880L10,98@3777L492,114@4401L10,112@4283L455,126@4789L301,135@5104L41,138@5193L238,146@5445L38,151@5618L10,149@5524L384:DeviceSetupScreen.kt#u0yh0w"

    invoke-static {v1, v2, v3}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerStart(Landroidx/compose/runtime/Composer;ILjava/lang/String;)V

    sget-object v2, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    move-object/from16 v54, v2

    check-cast v54, Landroidx/compose/ui/Modifier;

    const/16 v57, 0x2

    const/16 v58, 0x0

    const v55, 0x3f19999a    # 0.6f

    const/16 v56, 0x0

    invoke-static/range {v53 .. v58}, Landroidx/compose/foundation/layout/ColumnScope;->weight$default(Landroidx/compose/foundation/layout/ColumnScope;Landroidx/compose/ui/Modifier;FZILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v2

    const/4 v3, 0x0

    invoke-static {v2, v1, v3}, Landroidx/compose/foundation/layout/SpacerKt;->Spacer(Landroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;I)V

    .line 101
    sget-object v2, Landroidx/compose/material3/MaterialTheme;->INSTANCE:Landroidx/compose/material3/MaterialTheme;

    sget v3, Landroidx/compose/material3/MaterialTheme;->$stable:I

    invoke-virtual {v2, v1, v3}, Landroidx/compose/material3/MaterialTheme;->getTypography(Landroidx/compose/runtime/Composer;I)Landroidx/compose/material3/Typography;

    move-result-object v2

    invoke-virtual {v2}, Landroidx/compose/material3/Typography;->getHeadlineLarge()Landroidx/compose/ui/text/TextStyle;

    move-result-object v54

    .line 102
    sget-object v2, Landroidx/compose/ui/text/font/FontWeight;->Companion:Landroidx/compose/ui/text/font/FontWeight$Companion;

    invoke-virtual {v2}, Landroidx/compose/ui/text/font/FontWeight$Companion;->getBold()Landroidx/compose/ui/text/font/FontWeight;

    move-result-object v59

    .line 103
    const/16 v2, 0x1e

    invoke-static {v2}, Landroidx/compose/ui/unit/TextUnitKt;->getSp(I)J

    move-result-wide v57

    .line 104
    const/16 v2, 0x26

    invoke-static {v2}, Landroidx/compose/ui/unit/TextUnitKt;->getSp(I)J

    move-result-wide v76

    .line 101
    nop

    .line 103
    nop

    .line 102
    nop

    .line 101
    nop

    .line 104
    nop

    .line 101
    const v84, 0xfdfff9

    const/16 v85, 0x0

    const-wide/16 v55, 0x0

    const/16 v60, 0x0

    const/16 v61, 0x0

    const/16 v62, 0x0

    const/16 v63, 0x0

    const-wide/16 v64, 0x0

    const/16 v66, 0x0

    const/16 v67, 0x0

    const/16 v68, 0x0

    const-wide/16 v69, 0x0

    const/16 v71, 0x0

    const/16 v72, 0x0

    const/16 v73, 0x0

    const/16 v74, 0x0

    const/16 v75, 0x0

    const/16 v78, 0x0

    const/16 v79, 0x0

    const/16 v80, 0x0

    const/16 v81, 0x0

    const/16 v82, 0x0

    const/16 v83, 0x0

    invoke-static/range {v54 .. v85}, Landroidx/compose/ui/text/TextStyle;->copy-p1EtxEg$default(Landroidx/compose/ui/text/TextStyle;JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IIJLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;IILandroidx/compose/ui/text/style/TextMotion;ILjava/lang/Object;)Landroidx/compose/ui/text/TextStyle;

    move-result-object v74

    .line 106
    invoke-static {}, Lcom/example/ui/theme/ColorKt;->getTextPrimary()J

    move-result-wide v56

    .line 107
    sget-object v2, Landroidx/compose/ui/text/style/TextAlign;->Companion:Landroidx/compose/ui/text/style/TextAlign$Companion;

    invoke-virtual {v2}, Landroidx/compose/ui/text/style/TextAlign$Companion;->getStart-e0LSkKk()I

    move-result v2

    .line 108
    sget-object v3, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v3, Landroidx/compose/ui/Modifier;

    .line 109
    move-object/from16 v79, v0

    move-object/from16 v75, v1

    move/from16 v54, v2

    const/4 v0, 0x0

    const/4 v1, 0x1

    const/4 v2, 0x0

    .end local v0    # "$composer\\24":Landroidx/compose/runtime/Composer;
    .end local v1    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v75, "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v79, "$composer\\24":Landroidx/compose/runtime/Composer;
    invoke-static {v3, v0, v1, v2}, Landroidx/compose/foundation/layout/SizeKt;->fillMaxWidth$default(Landroidx/compose/ui/Modifier;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v58

    .line 110
    const/16 v0, 0xc

    .local v0, "$this$dp\\26":I
    const/4 v1, 0x0

    .line 320
    .local v1, "$i$f$getDp\\26\\110":I
    int-to-float v2, v0

    invoke-static {v2}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v62

    .line 110
    .end local v0    # "$this$dp\\26":I
    .end local v1    # "$i$f$getDp\\26\\110":I
    const/16 v63, 0x7

    const/16 v64, 0x0

    const/16 v59, 0x0

    const/16 v60, 0x0

    const/16 v61, 0x0

    invoke-static/range {v58 .. v64}, Landroidx/compose/foundation/layout/PaddingKt;->padding-qDBjuR0$default(Landroidx/compose/ui/Modifier;FFFFILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v55

    .line 100
    nop

    .line 110
    nop

    .line 106
    nop

    .line 107
    invoke-static/range {v54 .. v54}, Landroidx/compose/ui/text/style/TextAlign;->box-impl(I)Landroidx/compose/ui/text/style/TextAlign;

    move-result-object v66

    .line 101
    nop

    .line 99
    const-wide/16 v58, 0x0

    const/16 v60, 0x0

    const/16 v61, 0x0

    const/16 v62, 0x0

    const-wide/16 v63, 0x0

    const/16 v65, 0x0

    const-wide/16 v67, 0x0

    const/16 v69, 0x0

    const/16 v70, 0x0

    const/16 v71, 0x0

    const/16 v72, 0x0

    const/16 v76, 0x1b6

    const/16 v77, 0x0

    const v78, 0xfdf8

    const-string v54, "What device are you\nsetting up?"

    invoke-static/range {v54 .. v78}, Landroidx/compose/material3/TextKt;->Text--4IGK_g(Ljava/lang/String;Landroidx/compose/ui/Modifier;JJLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V

    .line 115
    move-object/from16 v0, v75

    .end local v75    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v0, "$composer\\25":Landroidx/compose/runtime/Composer;
    sget-object v1, Landroidx/compose/material3/MaterialTheme;->INSTANCE:Landroidx/compose/material3/MaterialTheme;

    sget v2, Landroidx/compose/material3/MaterialTheme;->$stable:I

    invoke-virtual {v1, v0, v2}, Landroidx/compose/material3/MaterialTheme;->getTypography(Landroidx/compose/runtime/Composer;I)Landroidx/compose/material3/Typography;

    move-result-object v1

    invoke-virtual {v1}, Landroidx/compose/material3/Typography;->getBodyLarge()Landroidx/compose/ui/text/TextStyle;

    move-result-object v80

    .line 116
    invoke-static/range {v16 .. v16}, Landroidx/compose/ui/unit/TextUnitKt;->getSp(I)J

    move-result-wide v83

    .line 115
    nop

    .line 117
    const/16 v1, 0x16

    invoke-static {v1}, Landroidx/compose/ui/unit/TextUnitKt;->getSp(I)J

    move-result-wide v102

    .line 115
    const v110, 0xfdfffd

    const/16 v111, 0x0

    const-wide/16 v81, 0x0

    const/16 v86, 0x0

    const/16 v87, 0x0

    const/16 v88, 0x0

    const/16 v89, 0x0

    const-wide/16 v90, 0x0

    const/16 v92, 0x0

    const/16 v93, 0x0

    const/16 v94, 0x0

    const-wide/16 v95, 0x0

    const/16 v97, 0x0

    const/16 v98, 0x0

    const/16 v99, 0x0

    const/16 v100, 0x0

    const/16 v101, 0x0

    const/16 v104, 0x0

    const/16 v105, 0x0

    const/16 v106, 0x0

    const/16 v107, 0x0

    const/16 v108, 0x0

    const/16 v109, 0x0

    invoke-static/range {v80 .. v111}, Landroidx/compose/ui/text/TextStyle;->copy-p1EtxEg$default(Landroidx/compose/ui/text/TextStyle;JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IIJLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;IILandroidx/compose/ui/text/style/TextMotion;ILjava/lang/Object;)Landroidx/compose/ui/text/TextStyle;

    move-result-object v74

    .line 119
    invoke-static {}, Lcom/example/ui/theme/ColorKt;->getTextSecondary()J

    move-result-wide v56

    .line 120
    sget-object v1, Landroidx/compose/ui/text/style/TextAlign;->Companion:Landroidx/compose/ui/text/style/TextAlign$Companion;

    invoke-virtual {v1}, Landroidx/compose/ui/text/style/TextAlign$Companion;->getStart-e0LSkKk()I

    move-result v1

    .line 121
    sget-object v2, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v2, Landroidx/compose/ui/Modifier;

    .line 122
    move/from16 v16, v1

    const/4 v0, 0x1

    const/4 v1, 0x0

    const/4 v3, 0x0

    .end local v0    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .restart local v75    # "$composer\\25":Landroidx/compose/runtime/Composer;
    invoke-static {v2, v3, v0, v1}, Landroidx/compose/foundation/layout/SizeKt;->fillMaxWidth$default(Landroidx/compose/ui/Modifier;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v58

    .line 123
    const/16 v0, 0x24

    .local v0, "$this$dp\\27":I
    const/4 v1, 0x0

    .line 321
    .local v1, "$i$f$getDp\\27\\123":I
    int-to-float v2, v0

    invoke-static {v2}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v62

    .line 123
    .end local v0    # "$this$dp\\27":I
    .end local v1    # "$i$f$getDp\\27\\123":I
    const/16 v63, 0x7

    const/16 v64, 0x0

    const/16 v59, 0x0

    const/16 v60, 0x0

    const/16 v61, 0x0

    invoke-static/range {v58 .. v64}, Landroidx/compose/foundation/layout/PaddingKt;->padding-qDBjuR0$default(Landroidx/compose/ui/Modifier;FFFFILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v55

    .line 114
    nop

    .line 123
    nop

    .line 119
    nop

    .line 120
    invoke-static/range {v16 .. v16}, Landroidx/compose/ui/text/style/TextAlign;->box-impl(I)Landroidx/compose/ui/text/style/TextAlign;

    move-result-object v66

    .line 115
    nop

    .line 113
    const-wide/16 v58, 0x0

    const/16 v60, 0x0

    const/16 v61, 0x0

    const/16 v62, 0x0

    const-wide/16 v63, 0x0

    const-string v54, "Choose the device you\'re installing this app on"

    invoke-static/range {v54 .. v78}, Landroidx/compose/material3/TextKt;->Text--4IGK_g(Ljava/lang/String;Landroidx/compose/ui/Modifier;JJLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V

    .line 133
    sget-object v0, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v0, Landroidx/compose/ui/Modifier;

    const/4 v1, 0x1

    const/4 v2, 0x0

    const/4 v3, 0x0

    invoke-static {v0, v3, v1, v2}, Landroidx/compose/foundation/layout/SizeKt;->fillMaxWidth$default(Landroidx/compose/ui/Modifier;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v0

    .line 128
    nop

    .line 129
    nop

    .line 130
    nop

    .line 132
    nop

    .line 133
    nop

    .line 131
    shl-int/lit8 v2, v12, 0x6

    and-int/lit16 v2, v2, 0x380

    const v16, 0x36c36

    or-int v2, v2, v16

    .line 127
    move-object/from16 v16, v8

    .end local v8    # "measurePolicy\\7":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v16, "measurePolicy\\7":Landroidx/compose/ui/layout/MeasurePolicy;
    const/4 v8, 0x0

    move-object/from16 v54, v4

    move-object v4, v0

    .end local v4    # "verticalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Vertical;
    .local v54, "verticalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Vertical;
    const-string v0, "\ud83d\udcf1"

    move/from16 v55, v1

    const-string v1, "I\'M A PHONE"

    move/from16 v56, v3

    const-string v3, "btn_select_phone"

    move-object/from16 p3, v26

    move-object/from16 v26, v5

    move-object/from16 v5, p3

    move/from16 p3, v9

    move-object/from16 v80, v48

    move-object/from16 v22, v54

    move/from16 v10, v55

    move/from16 v9, v56

    move-object/from16 v81, v79

    move-object/from16 v48, v6

    move-object/from16 v79, v7

    move-object/from16 v6, v75

    move v7, v2

    move-object/from16 v2, p0

    .end local v7    # "materialized\\19":Landroidx/compose/ui/Modifier;
    .end local v9    # "$changed\\9":I
    .end local v54    # "verticalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Vertical;
    .end local v75    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v5, "phoneFocusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v6, "$composer\\25":Landroidx/compose/runtime/Composer;
    .local v22, "verticalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Vertical;
    .local v26, "$composer\\18":Landroidx/compose/runtime/Composer;
    .local v48, "measurePolicy\\18":Landroidx/compose/ui/layout/MeasurePolicy;
    .local v79, "materialized\\19":Landroidx/compose/ui/Modifier;
    .local v80, "factory\\20":Lkotlin/jvm/functions/Function0;
    .local v81, "$composer\\24":Landroidx/compose/runtime/Composer;
    .local p3, "$changed\\9":I
    invoke-static/range {v0 .. v8}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Ljava/lang/String;Landroidx/compose/ui/Modifier;Landroidx/compose/ui/focus/FocusRequester;Landroidx/compose/runtime/Composer;II)V

    .line 136
    move-object/from16 v82, v5

    .end local v5    # "phoneFocusRequester":Landroidx/compose/ui/focus/FocusRequester;
    .local v82, "phoneFocusRequester":Landroidx/compose/ui/focus/FocusRequester;
    sget-object v0, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v0, Landroidx/compose/ui/Modifier;

    const/16 v1, 0x14

    .local v1, "$this$dp\\28":I
    const/4 v2, 0x0

    .line 322
    .local v2, "$i$f$getDp\\28\\136":I
    int-to-float v3, v1

    invoke-static {v3}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v1

    .line 136
    .end local v1    # "$this$dp\\28":I
    .end local v2    # "$i$f$getDp\\28\\136":I
    invoke-static {v0, v1}, Landroidx/compose/foundation/layout/SizeKt;->height-3ABfNKs(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;

    move-result-object v0

    move/from16 v1, p2

    invoke-static {v0, v6, v1}, Landroidx/compose/foundation/layout/SpacerKt;->Spacer(Landroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;I)V

    .line 140
    nop

    .line 141
    nop

    .line 142
    nop

    .line 143
    nop

    .line 144
    sget-object v0, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    check-cast v0, Landroidx/compose/ui/Modifier;

    const/4 v2, 0x0

    invoke-static {v0, v9, v10, v2}, Landroidx/compose/foundation/layout/SizeKt;->fillMaxWidth$default(Landroidx/compose/ui/Modifier;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v4

    shl-int/lit8 v0, v12, 0x3

    and-int/lit16 v0, v0, 0x380

    or-int/lit16 v7, v0, 0x6c36

    .line 139
    const/4 v5, 0x0

    const/16 v8, 0x20

    const-string v0, "\ud83d\udcfa"

    const-string v1, "I\'M A TV"

    const-string v3, "btn_select_tv"

    move-object/from16 v2, p1

    invoke-static/range {v0 .. v8}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSelectionButton(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Ljava/lang/String;Landroidx/compose/ui/Modifier;Landroidx/compose/ui/focus/FocusRequester;Landroidx/compose/runtime/Composer;II)V

    .line 147
    sget-object v0, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    move-object/from16 v54, v0

    check-cast v54, Landroidx/compose/ui/Modifier;

    const/16 v57, 0x2

    const/16 v58, 0x0

    const/high16 v55, 0x3f800000    # 1.0f

    const/16 v56, 0x0

    invoke-static/range {v53 .. v58}, Landroidx/compose/foundation/layout/ColumnScope;->weight$default(Landroidx/compose/foundation/layout/ColumnScope;Landroidx/compose/ui/Modifier;FZILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v0

    const/4 v3, 0x0

    invoke-static {v0, v6, v3}, Landroidx/compose/foundation/layout/SpacerKt;->Spacer(Landroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;I)V

    .line 152
    sget-object v0, Landroidx/compose/material3/MaterialTheme;->INSTANCE:Landroidx/compose/material3/MaterialTheme;

    sget v1, Landroidx/compose/material3/MaterialTheme;->$stable:I

    invoke-virtual {v0, v6, v1}, Landroidx/compose/material3/MaterialTheme;->getTypography(Landroidx/compose/runtime/Composer;I)Landroidx/compose/material3/Typography;

    move-result-object v0

    invoke-virtual {v0}, Landroidx/compose/material3/Typography;->getBodyMedium()Landroidx/compose/ui/text/TextStyle;

    move-result-object v83

    .line 153
    const/16 v0, 0xf

    invoke-static {v0}, Landroidx/compose/ui/unit/TextUnitKt;->getSp(I)J

    move-result-wide v86

    .line 154
    sget-object v0, Landroidx/compose/ui/text/font/FontWeight;->Companion:Landroidx/compose/ui/text/font/FontWeight$Companion;

    invoke-virtual {v0}, Landroidx/compose/ui/text/font/FontWeight$Companion;->getNormal()Landroidx/compose/ui/text/font/FontWeight;

    move-result-object v88

    .line 152
    const v113, 0xfffff9

    const/16 v114, 0x0

    const-wide/16 v84, 0x0

    const/16 v90, 0x0

    const/16 v91, 0x0

    const-wide/16 v93, 0x0

    const/16 v95, 0x0

    const/16 v96, 0x0

    const-wide/16 v98, 0x0

    const/16 v100, 0x0

    const/16 v101, 0x0

    const/16 v102, 0x0

    const/16 v103, 0x0

    const/16 v104, 0x0

    const-wide/16 v105, 0x0

    const/16 v107, 0x0

    const/16 v108, 0x0

    const/16 v110, 0x0

    const/16 v111, 0x0

    const/16 v112, 0x0

    invoke-static/range {v83 .. v114}, Landroidx/compose/ui/text/TextStyle;->copy-p1EtxEg$default(Landroidx/compose/ui/text/TextStyle;JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IIJLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;IILandroidx/compose/ui/text/style/TextMotion;ILjava/lang/Object;)Landroidx/compose/ui/text/TextStyle;

    move-result-object v74

    .line 156
    invoke-static {}, Lcom/example/ui/theme/ColorKt;->getTextMuted()J

    move-result-wide v56

    .line 157
    sget-object v0, Landroidx/compose/ui/text/style/TextAlign;->Companion:Landroidx/compose/ui/text/style/TextAlign$Companion;

    invoke-virtual {v0}, Landroidx/compose/ui/text/style/TextAlign$Companion;->getCenter-e0LSkKk()I

    move-result v0

    .line 158
    sget-object v1, Landroidx/compose/ui/Modifier;->Companion:Landroidx/compose/ui/Modifier$Companion;

    move-object/from16 v58, v1

    check-cast v58, Landroidx/compose/ui/Modifier;

    const/16 v1, 0x10

    .local v1, "$this$dp\\29":I
    const/4 v2, 0x0

    .line 323
    .local v2, "$i$f$getDp\\29\\158":I
    int-to-float v3, v1

    invoke-static {v3}, Landroidx/compose/ui/unit/Dp;->constructor-impl(F)F

    move-result v62

    .line 158
    .end local v1    # "$this$dp\\29":I
    .end local v2    # "$i$f$getDp\\29\\158":I
    const/16 v63, 0x7

    const/16 v64, 0x0

    const/16 v59, 0x0

    const/16 v60, 0x0

    const/16 v61, 0x0

    invoke-static/range {v58 .. v64}, Landroidx/compose/foundation/layout/PaddingKt;->padding-qDBjuR0$default(Landroidx/compose/ui/Modifier;FFFFILjava/lang/Object;)Landroidx/compose/ui/Modifier;

    move-result-object v55

    .line 151
    nop

    .line 158
    nop

    .line 156
    nop

    .line 157
    invoke-static {v0}, Landroidx/compose/ui/text/style/TextAlign;->box-impl(I)Landroidx/compose/ui/text/style/TextAlign;

    move-result-object v66

    .line 152
    nop

    .line 150
    const-wide/16 v58, 0x0

    const/16 v60, 0x0

    const/16 v61, 0x0

    const/16 v62, 0x0

    const-wide/16 v63, 0x0

    const-string v54, "Switch your device type"

    .end local v6    # "$composer\\25":Landroidx/compose/runtime/Composer;
    .restart local v75    # "$composer\\25":Landroidx/compose/runtime/Composer;
    invoke-static/range {v54 .. v78}, Landroidx/compose/material3/TextKt;->Text--4IGK_g(Ljava/lang/String;Landroidx/compose/ui/Modifier;JJLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V

    .line 96
    invoke-static/range {v75 .. v75}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 160
    nop

    .line 319
    .end local v50    # "$changed\\25":I
    .end local v51    # "$i$a$-Column-DeviceSetupScreenKt$DeviceSetupScreen$2$1\\25\\319\\14":I
    .end local v53    # "$this$DeviceSetupScreen_u24lambda_u243_u24lambda_u242\\25":Landroidx/compose/foundation/layout/ColumnScope;
    .end local v75    # "$composer\\25":Landroidx/compose/runtime/Composer;
    invoke-static/range {v81 .. v81}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 318
    .end local v27    # "$changed\\24":I
    .end local v49    # "$i$a$-Layout-ColumnKt$Column$1\\24\\318\\18":I
    .end local v81    # "$composer\\24":Landroidx/compose/runtime/Composer;
    nop

    .line 324
    invoke-interface/range {v26 .. v26}, Landroidx/compose/runtime/Composer;->endNode()V

    .line 297
    invoke-static/range {v26 .. v26}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 325
    nop

    .line 291
    .end local v44    # "$i$f$ReusableComposeNode\\20\\295":I
    .end local v46    # "$changed\\20":I
    .end local v80    # "factory\\20":Lkotlin/jvm/functions/Function0;
    invoke-static/range {v26 .. v26}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 326
    nop

    .line 288
    .end local v23    # "compositeKeyHash\\19":I
    .end local v42    # "$changed\\19":I
    .end local v43    # "$i$f$Layout\\19\\290":I
    .end local v52    # "localMap\\19":Landroidx/compose/runtime/CompositionLocalMap;
    .end local v79    # "materialized\\19":Landroidx/compose/ui/Modifier;
    invoke-static/range {v26 .. v26}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 327
    nop

    .line 87
    .end local v22    # "verticalArrangement\\18":Landroidx/compose/foundation/layout/Arrangement$Vertical;
    .end local v26    # "$composer\\18":Landroidx/compose/runtime/Composer;
    .end local v39    # "$changed\\18":I
    .end local v40    # "$i$f$Column\\18\\87":I
    .end local v45    # "modifier\\18":Landroidx/compose/ui/Modifier;
    .end local v47    # "horizontalAlignment\\18":Landroidx/compose/ui/Alignment$Horizontal;
    .end local v48    # "measurePolicy\\18":Landroidx/compose/ui/layout/MeasurePolicy;
    invoke-static/range {v38 .. v38}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 161
    nop

    .line 285
    .end local v31    # "$changed\\14":I
    .end local v32    # "$this$DeviceSetupScreen_u24lambda_u243\\14":Landroidx/compose/foundation/layout/BoxScope;
    .end local v35    # "$i$a$-Box-DeviceSetupScreenKt$DeviceSetupScreen$2\\14\\285\\0":I
    .end local v38    # "$composer\\14":Landroidx/compose/runtime/Composer;
    invoke-static/range {v37 .. v37}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 284
    .end local v28    # "$changed\\13":I
    .end local v29    # "$i$a$-Layout-BoxKt$Box$1\\13\\284\\7":I
    .end local v37    # "$composer\\13":Landroidx/compose/runtime/Composer;
    nop

    .line 328
    invoke-interface/range {v41 .. v41}, Landroidx/compose/runtime/Composer;->endNode()V

    .line 263
    invoke-static/range {v41 .. v41}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 329
    nop

    .line 257
    .end local v24    # "$i$f$ReusableComposeNode\\9\\261":I
    .end local v25    # "factory\\9":Lkotlin/jvm/functions/Function0;
    .end local p3    # "$changed\\9":I
    invoke-static/range {v41 .. v41}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 330
    nop

    .line 251
    .end local v19    # "$changed\\8":I
    .end local v20    # "$i$f$Layout\\8\\256":I
    .end local v21    # "compositeKeyHash\\8":I
    .end local v34    # "localMap\\8":Landroidx/compose/runtime/CompositionLocalMap;
    .end local v36    # "materialized\\8":Landroidx/compose/ui/Modifier;
    invoke-static/range {v41 .. v41}, Landroidx/compose/runtime/ComposerKt;->sourceInformationMarkerEnd(Landroidx/compose/runtime/Composer;)V

    .line 331
    nop

    .end local v15    # "propagateMinConstraints\\7":Z
    .end local v16    # "measurePolicy\\7":Landroidx/compose/ui/layout/MeasurePolicy;
    .end local v17    # "$changed\\7":I
    .end local v18    # "$i$f$Box\\7\\72":I
    .end local v30    # "modifier\\7":Landroidx/compose/ui/Modifier;
    .end local v33    # "contentAlignment\\7":Landroidx/compose/ui/Alignment;
    .end local v41    # "$composer\\7":Landroidx/compose/runtime/Composer;
    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->isTraceInProgress()Z

    move-result v0

    if-eqz v0, :cond_19

    invoke-static {}, Landroidx/compose/runtime/ComposerKt;->traceEventEnd()V

    .line 162
    .end local v82    # "phoneFocusRequester":Landroidx/compose/ui/focus/FocusRequester;
    :cond_19
    move v3, v13

    move-object v4, v14

    .end local v13    # "overscan":Z
    .end local v14    # "modifier":Landroidx/compose/ui/Modifier;
    .local v3, "overscan":Z
    .local v4, "modifier":Landroidx/compose/ui/Modifier;
    :goto_11
    invoke-interface {v11}, Landroidx/compose/runtime/Composer;->endRestartGroup()Landroidx/compose/runtime/ScopeUpdateScope;

    move-result-object v7

    if-eqz v7, :cond_1a

    new-instance v0, Lcom/example/localcast/ui/common/DeviceSetupScreenKt$$ExternalSyntheticLambda0;

    move-object/from16 v1, p0

    move-object/from16 v2, p1

    move/from16 v5, p5

    move/from16 v6, p6

    invoke-direct/range {v0 .. v6}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt$$ExternalSyntheticLambda0;-><init>(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;ZLandroidx/compose/ui/Modifier;II)V

    invoke-interface {v7, v0}, Landroidx/compose/runtime/ScopeUpdateScope;->updateScope(Lkotlin/jvm/functions/Function2;)V

    :cond_1a
    return-void
.end method

.method static final DeviceSetupScreen$lambda$4(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;ZLandroidx/compose/ui/Modifier;IILandroidx/compose/runtime/Composer;I)Lkotlin/Unit;
    .locals 8

    or-int/lit8 v0, p4, 0x1

    invoke-static {v0}, Landroidx/compose/runtime/RecomposeScopeImplKt;->updateChangedFlags(I)I

    move-result v6

    move-object v1, p0

    move-object v2, p1

    move v3, p2

    move-object v4, p3

    move v7, p5

    move-object v5, p6

    invoke-static/range {v1 .. v7}, Lcom/example/localcast/ui/common/DeviceSetupScreenKt;->DeviceSetupScreen(Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;ZLandroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;II)V

    sget-object p0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object p0
.end method
