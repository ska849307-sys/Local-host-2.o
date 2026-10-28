.class public final Lcom/example/localcast/viewmodel/LocalCastViewModel;
.super Landroidx/lifecycle/AndroidViewModel;
.source "LocalCastViewModel.kt"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lcom/example/localcast/viewmodel/LocalCastViewModel$Companion;
    }
.end annotation

.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nLocalCastViewModel.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LocalCastViewModel.kt\ncom/example/localcast/viewmodel/LocalCastViewModel\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 StateFlow.kt\nkotlinx/coroutines/flow/StateFlowKt\n+ 4 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1379:1\n1#2:1380\n230#3,5:1381\n230#3,5:1388\n230#3,5:1393\n230#3,5:1398\n230#3,5:1406\n230#3,5:1411\n230#3,5:1416\n230#3,5:1421\n230#3,5:1426\n230#3,5:1431\n230#3,5:1436\n230#3,5:1441\n230#3,5:1474\n230#3,5:1483\n230#3,3:1492\n233#3,2:1498\n230#3,3:1500\n233#3,2:1506\n295#4,2:1386\n1761#4,3:1403\n774#4:1446\n865#4,2:1447\n774#4:1449\n865#4,2:1450\n360#4,7:1452\n774#4:1459\n865#4,2:1460\n774#4:1462\n865#4,2:1463\n360#4,7:1465\n295#4,2:1472\n774#4:1479\n865#4,2:1480\n1068#4:1482\n774#4:1488\n865#4,2:1489\n1068#4:1491\n774#4:1495\n865#4,2:1496\n774#4:1503\n865#4,2:1504\n*S KotlinDebug\n*F\n+ 1 LocalCastViewModel.kt\ncom/example/localcast/viewmodel/LocalCastViewModel\n*L\n296#1:1381,5\n309#1:1388,5\n321#1:1393,5\n325#1:1398,5\n353#1:1406,5\n391#1:1411,5\n559#1:1416,5\n568#1:1421,5\n580#1:1426,5\n591#1:1431,5\n605#1:1436,5\n614#1:1441,5\n919#1:1474,5\n935#1:1483,5\n438#1:1492,3\n438#1:1498,2\n443#1:1500,3\n443#1:1506,2\n302#1:1386,2\n346#1:1403,3\n632#1:1446\n632#1:1447,2\n634#1:1449\n634#1:1450,2\n637#1:1452,7\n644#1:1459\n644#1:1460,2\n646#1:1462\n646#1:1463,2\n649#1:1465,7\n897#1:1472,2\n923#1:1479\n923#1:1480,2\n924#1:1482\n939#1:1488\n939#1:1489,2\n940#1:1491\n439#1:1495\n439#1:1496,2\n444#1:1503\n444#1:1504,2\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000\u00bc\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\u0008\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0004\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\u0008\u000b\n\u0002\u0010\u0007\n\u0002\u0008\u0006\n\u0002\u0010\u0008\n\u0002\u0008\u0008\n\u0002\u0010\u0002\n\u0002\u0008\u0018\n\u0002\u0018\u0002\n\u0002\u0008\u0005\n\u0002\u0018\u0002\n\u0002\u0008*\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\t\n\u0002\u0018\u0002\n\u0002\u0008\n\n\u0002\u0018\u0002\n\u0002\u0008\u0011\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0010\t\n\u0002\u0008 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u001c\n\u0002\u0018\u0002\n\u0002\u0008\t\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0007\n\u0002\u0018\u0002\n\u0002\u0008\u000c\n\u0002\u0018\u0002\n\u0002\u0008\u0005\n\u0002\u0018\u0002\n\u0002\u0008\u0008\u0008\u0007\u0018\u0000 \u00cb\u00022\u00020\u0001:\u0002\u00cb\u0002B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0004\u0008\u0004\u0010\u0005J\u0006\u0010Q\u001a\u00020RJ\u0007\u0010\u008d\u0001\u001a\u00020RJ\u0007\u0010\u008e\u0001\u001a\u00020RJ\u0007\u0010\u008f\u0001\u001a\u00020RJ\u0007\u0010\u0090\u0001\u001a\u00020RJ\u0010\u0010\u00a6\u0001\u001a\u00020R2\u0007\u0010\u00a7\u0001\u001a\u00020\u0013J\u001a\u0010\u00a8\u0001\u001a\u00020R2\u000b\u0008\u0002\u0010\u00a9\u0001\u001a\u0004\u0018\u00010\u0011\u00a2\u0006\u0003\u0010\u00aa\u0001J\u0010\u0010\u00ab\u0001\u001a\u00020R2\u0007\u0010\u00ac\u0001\u001a\u00020\u0013J\u0010\u0010\u00ad\u0001\u001a\u00020R2\u0007\u0010\u000c\u001a\u00030\u00ae\u0001J\u0007\u0010\u00af\u0001\u001a\u00020RJ\u0007\u0010\u00b0\u0001\u001a\u00020RJ\t\u0010\u00b1\u0001\u001a\u00020RH\u0002J\u0007\u0010\u00b2\u0001\u001a\u00020RJ\u0007\u0010\u00b3\u0001\u001a\u00020RJ\u0007\u0010\u00b4\u0001\u001a\u00020RJ\u0007\u0010\u00b5\u0001\u001a\u00020RJ\u0010\u0010\u00b6\u0001\u001a\u00020R2\u0007\u0010\u00b7\u0001\u001a\u00020\u0013J\u0007\u0010\u00c0\u0001\u001a\u00020\u0011J\u0010\u0010\u00c1\u0001\u001a\u00020R2\u0007\u0010\u00b7\u0001\u001a\u00020\u0015J\u0007\u0010\u00c2\u0001\u001a\u00020RJ\u0007\u0010\u00c3\u0001\u001a\u00020RJ\u0010\u0010\u00c4\u0001\u001a\u00020R2\u0007\u0010\u00b7\u0001\u001a\u00020\u0015J\u0010\u0010\u00c5\u0001\u001a\u00020R2\u0007\u0010\u00c6\u0001\u001a\u00020\u001dJ\u0010\u0010\u00c7\u0001\u001a\u00020R2\u0007\u0010\u00c6\u0001\u001a\u00020!J\u0007\u0010\u00c8\u0001\u001a\u00020RJ9\u0010\u00c9\u0001\u001a\u00020R2\u0008\u0010\u00ca\u0001\u001a\u00030\u00cb\u00012\u0007\u0010\u00cc\u0001\u001a\u00020\u00132\u0007\u0010\u00cd\u0001\u001a\u00020\u00132\u0008\u0010\u00ce\u0001\u001a\u00030\u00cf\u00012\n\u0008\u0002\u0010\u00d0\u0001\u001a\u00030\u00cf\u0001J\u0007\u0010\u00d1\u0001\u001a\u00020RJ\u0007\u0010\u00d2\u0001\u001a\u00020RJ\u0007\u0010\u00d3\u0001\u001a\u00020\u0013J\u0010\u0010\u00d4\u0001\u001a\u00020R2\u0007\u0010\u00d5\u0001\u001a\u00020\u0013J\u001a\u0010\u00d6\u0001\u001a\u00020R2\u0008\u0010\u00ca\u0001\u001a\u00030\u00cb\u00012\u0007\u0010\u00cd\u0001\u001a\u00020\u0013J\u0010\u0010\u00d7\u0001\u001a\u00020R2\u0007\u0010\u00d8\u0001\u001a\u00020IJ\u0010\u0010\u00d9\u0001\u001a\u00020R2\u0007\u0010\u00a9\u0001\u001a\u00020\u0011J\u0010\u0010\u00da\u0001\u001a\u00020R2\u0007\u0010\u00db\u0001\u001a\u00020-J\u0007\u0010\u00dc\u0001\u001a\u00020RJ\u0007\u0010\u00dd\u0001\u001a\u00020RJ\u0007\u0010\u00de\u0001\u001a\u00020RJ\u0010\u0010\u00df\u0001\u001a\u00020R2\u0007\u0010\u00e0\u0001\u001a\u00020BJ\t\u0010\u00e1\u0001\u001a\u00020RH\u0002J\u0010\u0010\u00e2\u0001\u001a\u00020R2\u0007\u0010\u00e3\u0001\u001a\u00020IJ\u0010\u0010\u00e4\u0001\u001a\u00020R2\u0007\u0010\u00e3\u0001\u001a\u00020IJ\u0010\u0010\u00e5\u0001\u001a\u00020R2\u0007\u0010\u00e6\u0001\u001a\u00020IJ\u0010\u0010\u00e7\u0001\u001a\u00020R2\u0007\u0010\u00e6\u0001\u001a\u00020IJ\u0010\u0010\u00e8\u0001\u001a\u00020R2\u0007\u0010\u00e6\u0001\u001a\u00020IJ\u0010\u0010\u00e9\u0001\u001a\u00020R2\u0007\u0010\u00ea\u0001\u001a\u00020qJ\u0010\u0010\u00eb\u0001\u001a\u00020R2\u0007\u0010\u00ea\u0001\u001a\u00020qJ\u0007\u0010\u00ec\u0001\u001a\u00020RJ:\u0010\u00ed\u0001\u001a\u00020R2\u0007\u0010\u00ee\u0001\u001a\u00020k2\u0010\u0008\u0002\u0010\u00ef\u0001\u001a\t\u0012\u0004\u0012\u00020R0\u00f0\u00012\u0016\u0008\u0002\u0010\u00f1\u0001\u001a\u000f\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020R0\u00f2\u0001J\u0007\u0010\u00f3\u0001\u001a\u00020RJ\u0007\u0010\u00f4\u0001\u001a\u00020RJL\u0010\u00f5\u0001\u001a\u00020R2\u0007\u0010\u00f6\u0001\u001a\u00020\u00132\u0007\u0010\u00f7\u0001\u001a\u00020I2\u0007\u0010\u00f8\u0001\u001a\u00020\u00132\u0010\u0008\u0002\u0010\u00f9\u0001\u001a\t\u0012\u0004\u0012\u00020R0\u00f0\u00012\u0016\u0008\u0002\u0010\u00f1\u0001\u001a\u000f\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u00020R0\u00f2\u0001J\u0010\u0010\u00fa\u0001\u001a\u00020R2\u0007\u0010\u00f6\u0001\u001a\u00020\u0013J\u0007\u0010\u00fb\u0001\u001a\u00020RJ\u0014\u0010\u00fc\u0001\u001a\u0004\u0018\u0001062\t\u0010\u00fd\u0001\u001a\u0004\u0018\u00010-J$\u0010\u00fe\u0001\u001a\u00020R2\u0007\u0010\u00fd\u0001\u001a\u00020-2\u0008\u0010\u00ff\u0001\u001a\u00030\u00cf\u00012\u0008\u0010\u00d0\u0001\u001a\u00030\u00cf\u0001J\u0010\u0010\u0080\u0002\u001a\u00020R2\u0007\u0010\u00fd\u0001\u001a\u00020-J\u0007\u0010\u0081\u0002\u001a\u00020RJ\"\u0010\u0082\u0002\u001a\u00020R2\u0007\u0010\u0083\u0002\u001a\u0002062\u0010\u0008\u0002\u0010\u0084\u0002\u001a\t\u0012\u0004\u0012\u00020R0\u00f0\u0001J\u0010\u0010\u0086\u0002\u001a\u00020R2\u0007\u0010\u00fd\u0001\u001a\u00020-J\u0007\u0010\u0087\u0002\u001a\u00020RJ\u0007\u0010\u0088\u0002\u001a\u00020RJ\u001d\u0010\u0089\u0002\u001a\u00020R2\u0007\u0010\u00fd\u0001\u001a\u00020-2\u000b\u0008\u0002\u0010\u008a\u0002\u001a\u0004\u0018\u00010\u0013J\u0010\u0010\u008b\u0002\u001a\u00020R2\u0007\u0010\u008c\u0002\u001a\u00020\u0013J\u0007\u0010\u008d\u0002\u001a\u00020RJ\u0010\u0010\u00ac\u0002\u001a\u00020R2\u0007\u0010\u00ad\u0002\u001a\u00020\u0013J\\\u0010\u00ae\u0002\u001a\u00020R2\u0007\u0010\u00af\u0002\u001a\u00020\u00132\u0008\u0010\u00b0\u0002\u001a\u00030\u00b1\u00022\t\u0008\u0002\u0010\u00b2\u0002\u001a\u00020\u00132\t\u0008\u0002\u0010\u00b3\u0002\u001a\u00020B2\t\u0008\u0002\u0010\u00b4\u0002\u001a\u00020B2\t\u0008\u0002\u0010\u00b5\u0002\u001a\u00020B2\t\u0008\u0002\u0010\u00b6\u0002\u001a\u00020B2\t\u0008\u0002\u0010\u00b7\u0002\u001a\u00020\u0013J\u0007\u0010\u00b8\u0002\u001a\u00020RJ\u0007\u0010\u00b9\u0002\u001a\u00020RJ\u0011\u0010\u00ba\u0002\u001a\u00020R2\u0008\u0010\u00bb\u0002\u001a\u00030\u009d\u0002J\u0011\u0010\u00bc\u0002\u001a\u00020R2\u0008\u0010\u00bd\u0002\u001a\u00030\u00be\u0002J\u0011\u0010\u00bf\u0002\u001a\u00020R2\u0008\u0010\u00bd\u0002\u001a\u00030\u00be\u0002J\u0011\u0010\u00c0\u0002\u001a\u00020R2\u0008\u0010\u00bd\u0002\u001a\u00030\u00be\u0002J\u0011\u0010\u00c1\u0002\u001a\u00020R2\u0008\u0010\u00bd\u0002\u001a\u00030\u00be\u0002J\u0011\u0010\u00c2\u0002\u001a\u00020R2\u0008\u0010\u00bd\u0002\u001a\u00030\u00be\u0002J\u0011\u0010\u00c7\u0002\u001a\u00020R2\u0008\u0010\u00c8\u0002\u001a\u00030\u00c4\u0002J\u0007\u0010\u00c9\u0002\u001a\u00020RJ\t\u0010\u00ca\u0002\u001a\u00020RH\u0014R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0008\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000c\u001a\u00020\rX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\u0008\u0012\u0004\u0012\u00020\u00150\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u0018\u001a\u0008\u0012\u0004\u0012\u00020\u00150\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u001a\u0010\u001bR\u0014\u0010\u001c\u001a\u0008\u0012\u0004\u0012\u00020\u001d0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u001e\u001a\u0008\u0012\u0004\u0012\u00020\u001d0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u001f\u0010\u001bR\u0014\u0010 \u001a\u0008\u0012\u0004\u0012\u00020!0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\"\u001a\u0008\u0012\u0004\u0012\u00020!0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008#\u0010\u001bR\u0014\u0010$\u001a\u0008\u0012\u0004\u0012\u00020%0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010&\u001a\u0008\u0012\u0004\u0012\u00020%0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\'\u0010\u001bR\u001d\u0010(\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020*0)0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008+\u0010\u001bR\u001d\u0010,\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020-0)0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008.\u0010\u001bR\u001d\u0010/\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u0002000)0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u00081\u0010\u001bR\u001d\u00102\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020-0)0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u00083\u0010\u001bR \u00104\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u000206050\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R#\u00107\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0013\u0012\u0004\u0012\u000206050\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u00088\u0010\u001bR\u001a\u00109\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u0002060)0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010:\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u0002060)0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008;\u0010\u001bR\u0016\u0010<\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010-0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010=\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010-0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008>\u0010\u001bR\u0014\u0010?\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010@\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008@\u0010\u001bR\u0014\u0010A\u001a\u0008\u0012\u0004\u0012\u00020B0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010C\u001a\u0008\u0012\u0004\u0012\u00020B0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008D\u0010\u001bR\u0016\u0010E\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010-0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010F\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010-0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008G\u0010\u001bR\u0014\u0010H\u001a\u0008\u0012\u0004\u0012\u00020I0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010J\u001a\u0008\u0012\u0004\u0012\u00020I0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008K\u0010\u001bR\u0014\u0010L\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010M\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008M\u0010\u001bR\u0016\u0010N\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010O\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00130\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008P\u0010\u001bR\u0014\u0010S\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010T\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008U\u0010\u001bR\u0014\u0010V\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010W\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008X\u0010\u001bR\u0014\u0010Y\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010Z\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008[\u0010\u001bR\u0014\u0010\\\u001a\u0008\u0012\u0004\u0012\u00020I0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010]\u001a\u0008\u0012\u0004\u0012\u00020I0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008^\u0010\u001bR\u0014\u0010_\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010`\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008a\u0010\u001bR\u0014\u0010b\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010c\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008c\u0010\u001bR\u0016\u0010d\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00130\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008f\u0010\u001bR\u001a\u0010g\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020-0)0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010h\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020-0)0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008i\u0010\u001bR\u001a\u0010j\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020k0)0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010l\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020k0)0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008m\u0010\u001bR\u0014\u0010n\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010o\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008o\u0010\u001bR\u0016\u0010p\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010q0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010r\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010q0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008s\u0010\u001bR\u0014\u0010t\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010u\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008u\u0010\u001bR\u0014\u0010v\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010w\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008w\u0010\u001bR\u0016\u0010x\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010k0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010y\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010k0\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008z\u0010\u001bR\u0016\u0010{\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010|\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00130\u0019\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008}\u0010\u001bR\u0014\u0010~\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0018\u0010\u007f\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0080\u0001\u0010\u001bR\u0015\u0010\u0081\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0082\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0083\u0001\u0010\u001bR\u0015\u0010\u0084\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0085\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0086\u0001\u0010\u001bR\u0015\u0010\u0087\u0001\u001a\u0008\u0012\u0004\u0012\u00020I0\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0088\u0001\u001a\u0008\u0012\u0004\u0012\u00020I0\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0089\u0001\u0010\u001bR\u0015\u0010\u008a\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u008b\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u008c\u0001\u0010\u001bR\u0015\u0010\u0091\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0092\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0093\u0001\u0010\u001bR\u0015\u0010\u0094\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0095\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0095\u0001\u0010\u001bR\u0015\u0010\u0096\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0097\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0098\u0001\u0010\u001bR\u0015\u0010\u0099\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u009a\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u009a\u0001\u0010\u001bR\u0016\u0010\u009b\u0001\u001a\t\u0012\u0005\u0012\u00030\u009c\u00010\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u009d\u0001\u001a\t\u0012\u0005\u0012\u00030\u009c\u00010\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u009e\u0001\u0010\u001bR\u0016\u0010\u009f\u0001\u001a\t\u0012\u0005\u0012\u00030\u00a0\u00010\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u00a1\u0001\u001a\t\u0012\u0005\u0012\u00030\u00a0\u00010\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u00a2\u0001\u0010\u001bR\u0012\u0010\u00a3\u0001\u001a\u0005\u0018\u00010\u00a4\u0001X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0012\u0010\u00a5\u0001\u001a\u0005\u0018\u00010\u00a4\u0001X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u00b8\u0001\u001a\t\u0012\u0005\u0012\u00030\u00b9\u00010\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u00ba\u0001\u001a\t\u0012\u0005\u0012\u00030\u00b9\u00010\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u00bb\u0001\u0010\u001bR\u0012\u0010\u00bc\u0001\u001a\u0005\u0018\u00010\u00a4\u0001X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0012\u0010\u00bd\u0001\u001a\u0005\u0018\u00010\u00a4\u0001X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0015\u0010\u00be\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u00bf\u0001\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u00bf\u0001\u0010\u001bR\u000f\u0010\u0085\u0002\u001a\u00020!X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0015\u0010\u008e\u0002\u001a\u00030\u008f\u0002\u00a2\u0006\n\n\u0000\u001a\u0006\u0008\u0090\u0002\u0010\u0091\u0002R\u0015\u0010\u0092\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0093\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00130\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0094\u0002\u0010\u001bR\u0018\u0010\u0095\u0002\u001a\u000b\u0012\u0007\u0012\u0005\u0018\u00010\u00cf\u00010\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001c\u0010\u0096\u0002\u001a\u000b\u0012\u0007\u0012\u0005\u0018\u00010\u00cf\u00010\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u0097\u0002\u0010\u001bR\u0018\u0010\u0098\u0002\u001a\u000b\u0012\u0007\u0012\u0005\u0018\u00010\u0099\u00020\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001c\u0010\u009a\u0002\u001a\u000b\u0012\u0007\u0012\u0005\u0018\u00010\u0099\u00020\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u009b\u0002\u0010\u001bR\u0018\u0010\u009c\u0002\u001a\u000b\u0012\u0007\u0012\u0005\u0018\u00010\u009d\u00020\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001c\u0010\u009e\u0002\u001a\u000b\u0012\u0007\u0012\u0005\u0018\u00010\u009d\u00020\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u009f\u0002\u0010\u001bR\u0015\u0010\u00a0\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u00a1\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u00a1\u0002\u0010\u001bR\u0015\u0010\u00a2\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u00a3\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u00a3\u0002\u0010\u001bR\u0015\u0010\u00a4\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u00a5\u0002\u001a\u0008\u0012\u0004\u0012\u00020\u00110\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u00a5\u0002\u0010\u001bR\u0016\u0010\u00a6\u0002\u001a\t\u0012\u0004\u0012\u00020I0\u00a7\u0002X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u00a8\u0002\u001a\t\u0012\u0004\u0012\u00020I0\u00a9\u0002\u00a2\u0006\n\n\u0000\u001a\u0006\u0008\u00aa\u0002\u0010\u00ab\u0002R\u0016\u0010\u00c3\u0002\u001a\t\u0012\u0005\u0012\u00030\u00c4\u00020\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u00c5\u0002\u001a\t\u0012\u0005\u0012\u00030\u00c4\u00020\u0019\u00a2\u0006\t\n\u0000\u001a\u0005\u0008\u00c6\u0002\u0010\u001b\u00a8\u0006\u00cc\u0002"
    }
    d2 = {
        "Lcom/example/localcast/viewmodel/LocalCastViewModel;",
        "Landroidx/lifecycle/AndroidViewModel;",
        "application",
        "Landroid/app/Application;",
        "<init>",
        "(Landroid/app/Application;)V",
        "repository",
        "Lcom/example/localcast/storage/MediaRepository;",
        "client",
        "Lcom/example/localcast/network/LocalCastClient;",
        "database",
        "Lcom/example/localcast/storage/db/AppDatabase;",
        "server",
        "Lcom/example/localcast/network/LocalNanoHttpServer;",
        "prefs",
        "Landroid/content/SharedPreferences;",
        "isRoleConfigured",
        "",
        "savedModeString",
        "",
        "initialAppMode",
        "Lcom/example/localcast/model/AppMode;",
        "_appMode",
        "Lkotlinx/coroutines/flow/MutableStateFlow;",
        "appMode",
        "Lkotlinx/coroutines/flow/StateFlow;",
        "getAppMode",
        "()Lkotlinx/coroutines/flow/StateFlow;",
        "_mobileScreen",
        "Lcom/example/localcast/viewmodel/MobileScreen;",
        "mobileScreen",
        "getMobileScreen",
        "_tvScreen",
        "Lcom/example/localcast/viewmodel/TvScreen;",
        "tvScreen",
        "getTvScreen",
        "_serverInfo",
        "Lcom/example/localcast/model/ServerInfo;",
        "serverInfo",
        "getServerInfo",
        "authorizedFolders",
        "",
        "Lcom/example/localcast/model/MediaFolder;",
        "getAuthorizedFolders",
        "mediaItems",
        "Lcom/example/localcast/model/MediaItem;",
        "getMediaItems",
        "transfers",
        "Lcom/example/localcast/model/TransferItem;",
        "getTransfers",
        "tvDownloads",
        "getTvDownloads",
        "_playbackHistory",
        "",
        "Lcom/example/localcast/model/PlaybackProgress;",
        "playbackHistory",
        "getPlaybackHistory",
        "_continueWatchingList",
        "continueWatchingList",
        "getContinueWatchingList",
        "_currentTrack",
        "currentTrack",
        "getCurrentTrack",
        "_isPlayingMusic",
        "isPlayingMusic",
        "_musicProgressSec",
        "",
        "musicProgressSec",
        "getMusicProgressSec",
        "_activeTvVideo",
        "activeTvVideo",
        "getActiveTvVideo",
        "_activePhotoIndex",
        "",
        "activePhotoIndex",
        "getActivePhotoIndex",
        "_isPhotoSlideshowActive",
        "isPhotoSlideshowActive",
        "_downloadNotice",
        "downloadNotice",
        "getDownloadNotice",
        "clearDownloadNotice",
        "",
        "_tvConnected",
        "tvConnected",
        "getTvConnected",
        "_tvConnectedDeviceName",
        "tvConnectedDeviceName",
        "getTvConnectedDeviceName",
        "_tvHost",
        "tvHost",
        "getTvHost",
        "_tvPort",
        "tvPort",
        "getTvPort",
        "_tvSessionToken",
        "tvSessionToken",
        "getTvSessionToken",
        "_isConnectingTv",
        "isConnectingTv",
        "_tvPairingError",
        "tvPairingError",
        "getTvPairingError",
        "_tvMediaList",
        "tvMediaList",
        "getTvMediaList",
        "_discoveredPhones",
        "Lcom/example/localcast/network/DiscoveredServer;",
        "discoveredPhones",
        "getDiscoveredPhones",
        "_isDiscoveringPhones",
        "isDiscoveringPhones",
        "_incomingPairRequest",
        "Lcom/example/localcast/model/IncomingPairRequest;",
        "incomingPairRequest",
        "getIncomingPairRequest",
        "_isPairingWaitingApproval",
        "isPairingWaitingApproval",
        "_isPairingApprovedAndConnected",
        "isPairingApprovedAndConnected",
        "_pairingPhoneTarget",
        "pairingPhoneTarget",
        "getPairingPhoneTarget",
        "_pairNotificationMessage",
        "pairNotificationMessage",
        "getPairNotificationMessage",
        "_tvOverscanPadding",
        "tvOverscanPadding",
        "getTvOverscanPadding",
        "_tvAudioBoost",
        "tvAudioBoost",
        "getTvAudioBoost",
        "_tvKeepScreenOn",
        "tvKeepScreenOn",
        "getTvKeepScreenOn",
        "_tvVideoResizeMode",
        "tvVideoResizeMode",
        "getTvVideoResizeMode",
        "_tvBufferAheadMode",
        "tvBufferAheadMode",
        "getTvBufferAheadMode",
        "toggleTvOverscanPadding",
        "toggleTvAudioBoost",
        "toggleTvKeepScreenOn",
        "cycleTvVideoResizeMode",
        "_browserUrl",
        "browserUrl",
        "getBrowserUrl",
        "_isVpnShieldEnabled",
        "isVpnShieldEnabled",
        "_vpnServerLocation",
        "vpnServerLocation",
        "getVpnServerLocation",
        "_isDesktopMode",
        "isDesktopMode",
        "_vpnState",
        "Lcom/example/localcast/model/VpnState;",
        "vpnState",
        "getVpnState",
        "_wifiState",
        "Lcom/example/localcast/model/WifiState;",
        "wifiState",
        "getWifiState",
        "vpnJob",
        "Lkotlinx/coroutines/Job;",
        "speedTestJob",
        "setBrowserUrl",
        "url",
        "toggleVpnShield",
        "enabled",
        "(Ljava/lang/Boolean;)V",
        "setVpnServerLocation",
        "location",
        "selectVpnServer",
        "Lcom/example/localcast/model/VpnServer;",
        "toggleVpnKillSwitch",
        "toggleVpnAdBlocker",
        "startVpnSimulation",
        "refreshWifiState",
        "runWifiSpeedTest",
        "optimizeWifiDns",
        "toggleDesktopMode",
        "setTvBufferAheadMode",
        "mode",
        "_diagnostics",
        "Lcom/example/localcast/model/NetworkDiagnosticsInfo;",
        "diagnostics",
        "getDiagnostics",
        "slideshowJob",
        "musicJob",
        "_isDeviceSetupScreenVisible",
        "isDeviceSetupScreenVisible",
        "isRoleAlreadySaved",
        "selectDeviceType",
        "showDeviceSetupScreen",
        "dismissDeviceSetupScreen",
        "setAppMode",
        "navigateMobile",
        "screen",
        "navigateTv",
        "refreshMediaFiles",
        "addPickedFile",
        "uri",
        "Landroid/net/Uri;",
        "mimeType",
        "name",
        "sizeBytes",
        "",
        "durationMs",
        "startSharing",
        "stopSharing",
        "regeneratePin",
        "toggleFolderAuthorization",
        "folderId",
        "addSafFolder",
        "setServerPort",
        "newPort",
        "setScreenAwake",
        "playTrack",
        "track",
        "toggleMusicPlayPause",
        "nextTrack",
        "prevTrack",
        "seekMusic",
        "fraction",
        "startMusicTimer",
        "selectPhoto",
        "index",
        "selectTvPhoto",
        "nextPhoto",
        "total",
        "prevPhoto",
        "togglePhotoSlideshow",
        "acceptPairRequest",
        "request",
        "declinePairRequest",
        "clearPairNotification",
        "requestOneClickPairing",
        "phone",
        "onConnected",
        "Lkotlin/Function0;",
        "onError",
        "Lkotlin/Function1;",
        "cancelPairingApprovalWait",
        "scanForPhones",
        "connectTvDirectly",
        "host",
        "port",
        "pin",
        "onSuccess",
        "setTvHost",
        "disconnectTv",
        "getSavedPlayback",
        "item",
        "savePlaybackPosition",
        "positionMs",
        "clearPlaybackPosition",
        "clearAllPlaybackHistory",
        "playContinueWatching",
        "record",
        "onNeedConnection",
        "previousTvScreen",
        "playTvVideo",
        "navigateTvBackFromPlayer",
        "fetchTvMedia",
        "downloadTvFile",
        "directStreamUri",
        "deleteTvDownloaded",
        "id",
        "runDiagnostics",
        "tvRemoteClient",
        "Lcom/example/localcast/remote/TvRemoteClient;",
        "getTvRemoteClient",
        "()Lcom/example/localcast/remote/TvRemoteClient;",
        "_targetTvIp",
        "targetTvIp",
        "getTargetTvIp",
        "_remoteLatency",
        "remoteLatency",
        "getRemoteLatency",
        "_tvStatusInfo",
        "Lcom/example/localcast/remote/TvStatusInfo;",
        "tvStatusInfo",
        "getTvStatusInfo",
        "_lastTvRemoteCommandReceived",
        "Lcom/example/localcast/remote/TvRemoteCommand;",
        "lastTvRemoteCommandReceived",
        "getLastTvRemoteCommandReceived",
        "_isTvBatteryOptIgnored",
        "isTvBatteryOptIgnored",
        "_isTvAccessibilityEnabled",
        "isTvAccessibilityEnabled",
        "_isTvBackgroundServiceRunning",
        "isTvBackgroundServiceRunning",
        "_remoteKeyEventFlow",
        "Lkotlinx/coroutines/flow/MutableSharedFlow;",
        "remoteKeyEventFlow",
        "Lkotlinx/coroutines/flow/SharedFlow;",
        "getRemoteKeyEventFlow",
        "()Lkotlinx/coroutines/flow/SharedFlow;",
        "setTargetTvIp",
        "ip",
        "sendRemoteCommand",
        "tvIp",
        "action",
        "Lcom/example/localcast/remote/TvRemoteAction;",
        "param",
        "dx",
        "dy",
        "x",
        "y",
        "text",
        "pingConnectedTv",
        "checkTvStatus",
        "onTvRemoteCommand",
        "cmd",
        "checkTvBackgroundPermissions",
        "context",
        "Landroid/content/Context;",
        "requestTvBatteryOptimization",
        "openTvAccessibilitySettings",
        "startTvBackgroundService",
        "stopTvBackgroundService",
        "_gamepadCustomization",
        "Lcom/example/localcast/viewmodel/GamepadCustomization;",
        "gamepadCustomization",
        "getGamepadCustomization",
        "saveGamepadCustomization",
        "customization",
        "resetGamepadCustomization",
        "onCleared",
        "Companion",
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

.field public static final Companion:Lcom/example/localcast/viewmodel/LocalCastViewModel$Companion;

.field private static final KEY_GAMEPAD_ACTION_SCALE:Ljava/lang/String; = "gamepad_action_scale"

.field private static final KEY_GAMEPAD_DPAD_SCALE:Ljava/lang/String; = "gamepad_dpad_scale"

.field private static final KEY_GAMEPAD_OVERALL_SCALE:Ljava/lang/String; = "gamepad_overall_scale"

.field private static final KEY_GAMEPAD_STICK_SCALE:Ljava/lang/String; = "gamepad_stick_scale"

.field private static final KEY_GAMEPAD_VERTICAL_OFFSET:Ljava/lang/String; = "gamepad_vertical_offset"

.field private static final KEY_ROLE_CONFIGURED:Ljava/lang/String; = "localcast_role_configured"

.field private static final KEY_SAVED_MODE:Ljava/lang/String; = "localcast_saved_mode"


# instance fields
.field private final _activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation
.end field

.field private final _activeTvVideo:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;"
        }
    .end annotation
.end field

.field private final _appMode:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/model/AppMode;",
            ">;"
        }
    .end annotation
.end field

.field private final _browserUrl:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _continueWatchingList:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/PlaybackProgress;",
            ">;>;"
        }
    .end annotation
.end field

.field private final _currentTrack:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;"
        }
    .end annotation
.end field

.field private final _diagnostics:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/model/NetworkDiagnosticsInfo;",
            ">;"
        }
    .end annotation
.end field

.field private final _discoveredPhones:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/network/DiscoveredServer;",
            ">;>;"
        }
    .end annotation
.end field

.field private final _downloadNotice:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _gamepadCustomization:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/viewmodel/GamepadCustomization;",
            ">;"
        }
    .end annotation
.end field

.field private final _incomingPairRequest:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/model/IncomingPairRequest;",
            ">;"
        }
    .end annotation
.end field

.field private final _isConnectingTv:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isDesktopMode:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isDiscoveringPhones:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isPairingApprovedAndConnected:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isPairingWaitingApproval:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isPhotoSlideshowActive:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isPlayingMusic:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isTvAccessibilityEnabled:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isTvBatteryOptIgnored:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _isVpnShieldEnabled:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _lastTvRemoteCommandReceived:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/remote/TvRemoteCommand;",
            ">;"
        }
    .end annotation
.end field

.field private final _mobileScreen:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/viewmodel/MobileScreen;",
            ">;"
        }
    .end annotation
.end field

.field private final _musicProgressSec:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Float;",
            ">;"
        }
    .end annotation
.end field

.field private final _pairNotificationMessage:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _pairingPhoneTarget:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/network/DiscoveredServer;",
            ">;"
        }
    .end annotation
.end field

.field private final _playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Lcom/example/localcast/model/PlaybackProgress;",
            ">;>;"
        }
    .end annotation
.end field

.field private final _remoteKeyEventFlow:Lkotlinx/coroutines/flow/MutableSharedFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableSharedFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation
.end field

.field private final _remoteLatency:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Long;",
            ">;"
        }
    .end annotation
.end field

.field private final _serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/model/ServerInfo;",
            ">;"
        }
    .end annotation
.end field

.field private final _targetTvIp:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvAudioBoost:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvBufferAheadMode:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvConnected:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvConnectedDeviceName:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvHost:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvKeepScreenOn:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvMediaList:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
        }
    .end annotation
.end field

.field private final _tvOverscanPadding:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvPairingError:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvPort:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvScreen:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/viewmodel/TvScreen;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvSessionToken:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvStatusInfo:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/remote/TvStatusInfo;",
            ">;"
        }
    .end annotation
.end field

.field private final _tvVideoResizeMode:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation
.end field

.field private final _vpnServerLocation:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final _vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/model/VpnState;",
            ">;"
        }
    .end annotation
.end field

.field private final _wifiState:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Lcom/example/localcast/model/WifiState;",
            ">;"
        }
    .end annotation
.end field

.field private final activePhotoIndex:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation
.end field

.field private final activeTvVideo:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;"
        }
    .end annotation
.end field

.field private final appMode:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/AppMode;",
            ">;"
        }
    .end annotation
.end field

.field private final authorizedFolders:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaFolder;",
            ">;>;"
        }
    .end annotation
.end field

.field private final browserUrl:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final client:Lcom/example/localcast/network/LocalCastClient;

.field private final continueWatchingList:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/PlaybackProgress;",
            ">;>;"
        }
    .end annotation
.end field

.field private final currentTrack:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;"
        }
    .end annotation
.end field

.field private final database:Lcom/example/localcast/storage/db/AppDatabase;

.field private final diagnostics:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/NetworkDiagnosticsInfo;",
            ">;"
        }
    .end annotation
.end field

.field private final discoveredPhones:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/network/DiscoveredServer;",
            ">;>;"
        }
    .end annotation
.end field

.field private final downloadNotice:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final gamepadCustomization:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/viewmodel/GamepadCustomization;",
            ">;"
        }
    .end annotation
.end field

.field private final incomingPairRequest:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/IncomingPairRequest;",
            ">;"
        }
    .end annotation
.end field

.field private final initialAppMode:Lcom/example/localcast/model/AppMode;

.field private final isConnectingTv:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isDesktopMode:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isDiscoveringPhones:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isPairingApprovedAndConnected:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isPairingWaitingApproval:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isPhotoSlideshowActive:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isPlayingMusic:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isRoleConfigured:Z

.field private final isTvAccessibilityEnabled:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isTvBatteryOptIgnored:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final isVpnShieldEnabled:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final lastTvRemoteCommandReceived:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/remote/TvRemoteCommand;",
            ">;"
        }
    .end annotation
.end field

.field private final mediaItems:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
        }
    .end annotation
.end field

.field private final mobileScreen:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/viewmodel/MobileScreen;",
            ">;"
        }
    .end annotation
.end field

.field private musicJob:Lkotlinx/coroutines/Job;

.field private final musicProgressSec:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Float;",
            ">;"
        }
    .end annotation
.end field

.field private final pairNotificationMessage:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final pairingPhoneTarget:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/network/DiscoveredServer;",
            ">;"
        }
    .end annotation
.end field

.field private final playbackHistory:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Lcom/example/localcast/model/PlaybackProgress;",
            ">;>;"
        }
    .end annotation
.end field

.field private final prefs:Landroid/content/SharedPreferences;

.field private previousTvScreen:Lcom/example/localcast/viewmodel/TvScreen;

.field private final remoteKeyEventFlow:Lkotlinx/coroutines/flow/SharedFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/SharedFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation
.end field

.field private final remoteLatency:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Long;",
            ">;"
        }
    .end annotation
.end field

.field private final repository:Lcom/example/localcast/storage/MediaRepository;

.field private final savedModeString:Ljava/lang/String;

.field private final server:Lcom/example/localcast/network/LocalNanoHttpServer;

.field private final serverInfo:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/ServerInfo;",
            ">;"
        }
    .end annotation
.end field

.field private slideshowJob:Lkotlinx/coroutines/Job;

.field private speedTestJob:Lkotlinx/coroutines/Job;

.field private final targetTvIp:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final transfers:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/TransferItem;",
            ">;>;"
        }
    .end annotation
.end field

.field private final tvAudioBoost:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final tvBufferAheadMode:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final tvConnected:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final tvConnectedDeviceName:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final tvDownloads:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
        }
    .end annotation
.end field

.field private final tvHost:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final tvKeepScreenOn:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final tvMediaList:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
        }
    .end annotation
.end field

.field private final tvOverscanPadding:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation
.end field

.field private final tvPairingError:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final tvPort:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation
.end field

.field private final tvRemoteClient:Lcom/example/localcast/remote/TvRemoteClient;

.field private final tvScreen:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/viewmodel/TvScreen;",
            ">;"
        }
    .end annotation
.end field

.field private final tvSessionToken:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final tvStatusInfo:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/remote/TvStatusInfo;",
            ">;"
        }
    .end annotation
.end field

.field private final tvVideoResizeMode:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation
.end field

.field private vpnJob:Lkotlinx/coroutines/Job;

.field private final vpnServerLocation:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field private final vpnState:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/VpnState;",
            ">;"
        }
    .end annotation
.end field

.field private final wifiState:Lkotlinx/coroutines/flow/StateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/WifiState;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method static constructor <clinit>()V
    .locals 2

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$Companion;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Lcom/example/localcast/viewmodel/LocalCastViewModel$Companion;-><init>(Lkotlin/jvm/internal/DefaultConstructorMarker;)V

    sput-object v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->Companion:Lcom/example/localcast/viewmodel/LocalCastViewModel$Companion;

    const/16 v0, 0x8

    sput v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->$stable:I

    return-void
.end method

.method public constructor <init>(Landroid/app/Application;)V
    .locals 26
    .param p1, "application"    # Landroid/app/Application;

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    const-string v2, "application"

    invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    invoke-direct/range {p0 .. p1}, Landroidx/lifecycle/AndroidViewModel;-><init>(Landroid/app/Application;)V

    .line 86
    new-instance v2, Lcom/example/localcast/storage/MediaRepository;

    move-object v3, v1

    check-cast v3, Landroid/content/Context;

    invoke-direct {v2, v3}, Lcom/example/localcast/storage/MediaRepository;-><init>(Landroid/content/Context;)V

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    .line 87
    new-instance v2, Lcom/example/localcast/network/LocalCastClient;

    move-object v3, v1

    check-cast v3, Landroid/content/Context;

    invoke-direct {v2, v3}, Lcom/example/localcast/network/LocalCastClient;-><init>(Landroid/content/Context;)V

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->client:Lcom/example/localcast/network/LocalCastClient;

    .line 88
    sget-object v2, Lcom/example/localcast/storage/db/AppDatabase;->Companion:Lcom/example/localcast/storage/db/AppDatabase$Companion;

    move-object v3, v1

    check-cast v3, Landroid/content/Context;

    invoke-virtual {v2, v3}, Lcom/example/localcast/storage/db/AppDatabase$Companion;->getInstance(Landroid/content/Context;)Lcom/example/localcast/storage/db/AppDatabase;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->database:Lcom/example/localcast/storage/db/AppDatabase;

    .line 92
    const-string v2, "localcast_device_prefs"

    const/4 v3, 0x0

    .line 152
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v4

    .line 142
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v5

    .line 92
    invoke-virtual {v1, v2, v3}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object v2

    const-string v6, "getSharedPreferences(...)"

    invoke-static {v2, v6}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    .line 94
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    const-string v6, "localcast_role_configured"

    invoke-interface {v2, v6, v3}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v2

    iput-boolean v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isRoleConfigured:Z

    .line 95
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    const-string v6, "localcast_saved_mode"

    const/4 v7, 0x0

    invoke-interface {v2, v6, v7}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->savedModeString:Ljava/lang/String;

    .line 96
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->savedModeString:Ljava/lang/String;

    .line 97
    const-string v6, "PHONE_SENDER"

    invoke-static {v2, v6}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_0

    sget-object v2, Lcom/example/localcast/model/AppMode;->PHONE_SENDER:Lcom/example/localcast/model/AppMode;

    goto :goto_0

    .line 98
    :cond_0
    const-string v6, "TV_RECEIVER"

    invoke-static {v2, v6}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_1

    sget-object v2, Lcom/example/localcast/model/AppMode;->TV_RECEIVER:Lcom/example/localcast/model/AppMode;

    goto :goto_0

    .line 99
    :cond_1
    sget-object v2, Lcom/example/localcast/model/AppMode;->PHONE_SENDER:Lcom/example/localcast/model/AppMode;

    .line 96
    :goto_0
    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->initialAppMode:Lcom/example/localcast/model/AppMode;

    .line 103
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->initialAppMode:Lcom/example/localcast/model/AppMode;

    invoke-static {v2}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_appMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 104
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_appMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->appMode:Lkotlinx/coroutines/flow/StateFlow;

    .line 107
    sget-object v2, Lcom/example/localcast/viewmodel/MobileScreen;->DASHBOARD:Lcom/example/localcast/viewmodel/MobileScreen;

    invoke-static {v2}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_mobileScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 108
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_mobileScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->mobileScreen:Lkotlinx/coroutines/flow/StateFlow;

    .line 110
    sget-object v2, Lcom/example/localcast/viewmodel/TvScreen;->WELCOME:Lcom/example/localcast/viewmodel/TvScreen;

    invoke-static {v2}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 111
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvScreen:Lkotlinx/coroutines/flow/StateFlow;

    .line 114
    nop

    .line 115
    nop

    .line 116
    sget-object v9, Lcom/example/localcast/model/ServerStatus;->SHARING:Lcom/example/localcast/model/ServerStatus;

    .line 117
    sget-object v2, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    const-string v6, "MANUFACTURER"

    invoke-static {v2, v6}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    move-object v6, v2

    check-cast v6, Ljava/lang/CharSequence;

    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    move-result v6

    const/4 v8, 0x1

    if-lez v6, :cond_2

    move v6, v8

    goto :goto_1

    :cond_2
    move v6, v3

    :goto_1
    if-eqz v6, :cond_3

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, v3}, Ljava/lang/String;->charAt(I)C

    move-result v10

    .line 1380
    nop

    .local v10, "it\\1":C
    const/4 v11, 0x0

    .line 117
    .local v11, "$i$a$-replaceFirstCharWithCharSequence-LocalCastViewModel$_serverInfo$1\\1\\117\\0":I
    invoke-static {v10}, Ljava/lang/String;->valueOf(C)Ljava/lang/String;

    move-result-object v12

    const-string v13, "null cannot be cast to non-null type java.lang.String"

    invoke-static {v12, v13}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;Ljava/lang/String;)V

    sget-object v13, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {v12, v13}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v12

    const-string v13, "toUpperCase(...)"

    invoke-static {v12, v13}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v12, Ljava/lang/CharSequence;

    .end local v10    # "it\\1":C
    .end local v11    # "$i$a$-replaceFirstCharWithCharSequence-LocalCastViewModel$_serverInfo$1\\1\\117\\0":I
    invoke-virtual {v6, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v2, v8}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v2

    const-string v10, "substring(...)"

    invoke-static {v2, v10}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    :cond_3
    sget-object v6, Landroid/os/Build;->MODEL:Ljava/lang/String;

    new-instance v10, Ljava/lang/StringBuilder;

    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v10, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v10, " "

    invoke-virtual {v2, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    check-cast v2, Ljava/lang/CharSequence;

    invoke-static {v2}, Lkotlin/text/StringsKt;->trim(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    check-cast v2, Ljava/lang/CharSequence;

    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    move-result v6

    if-nez v6, :cond_4

    move v6, v8

    goto :goto_2

    :cond_4
    move v6, v3

    :goto_2
    if-eqz v6, :cond_5

    .line 1380
    const/4 v2, 0x0

    .line 117
    .local v2, "$i$a$-ifEmpty-LocalCastViewModel$_serverInfo$2\\2\\117\\0":I
    nop

    .end local v2    # "$i$a$-ifEmpty-LocalCastViewModel$_serverInfo$2\\2\\117\\0":I
    const-string v2, "Android Phone"

    :cond_5
    move-object v10, v2

    check-cast v10, Ljava/lang/String;

    .line 118
    sget-object v2, Lcom/example/localcast/network/LocalNetworkManager;->INSTANCE:Lcom/example/localcast/network/LocalNetworkManager;

    invoke-virtual {v2}, Lcom/example/localcast/network/LocalNetworkManager;->getPrimaryIpAddress()Ljava/lang/String;

    move-result-object v11

    .line 119
    nop

    .line 120
    new-instance v2, Lkotlin/ranges/IntRange;

    const/16 v6, 0x3e8

    const/16 v12, 0x270f

    invoke-direct {v2, v6, v12}, Lkotlin/ranges/IntRange;-><init>(II)V

    sget-object v6, Lkotlin/random/Random;->Default:Lkotlin/random/Random$Default;

    check-cast v6, Lkotlin/random/Random;

    invoke-static {v2, v6}, Lkotlin/ranges/RangesKt;->random(Lkotlin/ranges/IntRange;Lkotlin/random/Random;)I

    move-result v2

    invoke-static {v2}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    move-result-object v13

    .line 115
    move v2, v8

    new-instance v8, Lcom/example/localcast/model/ServerInfo;

    const/16 v12, 0x1f90

    const/4 v14, 0x0

    const/4 v15, 0x0

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    const/16 v20, 0x7e0

    const/16 v21, 0x0

    invoke-direct/range {v8 .. v21}, Lcom/example/localcast/model/ServerInfo;-><init>(Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILkotlin/jvm/internal/DefaultConstructorMarker;)V

    .line 114
    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 123
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->serverInfo:Lkotlinx/coroutines/flow/StateFlow;

    .line 126
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v6}, Lcom/example/localcast/storage/MediaRepository;->getAuthorizedFolders()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->authorizedFolders:Lkotlinx/coroutines/flow/StateFlow;

    .line 127
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v6}, Lcom/example/localcast/storage/MediaRepository;->getMediaItems()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->mediaItems:Lkotlinx/coroutines/flow/StateFlow;

    .line 128
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v6}, Lcom/example/localcast/storage/MediaRepository;->getTransfers()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->transfers:Lkotlinx/coroutines/flow/StateFlow;

    .line 129
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v6}, Lcom/example/localcast/storage/MediaRepository;->getTvDownloads()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvDownloads:Lkotlinx/coroutines/flow/StateFlow;

    .line 132
    invoke-static {}, Lkotlin/collections/MapsKt;->emptyMap()Ljava/util/Map;

    move-result-object v6

    invoke-static {v6}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 133
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->playbackHistory:Lkotlinx/coroutines/flow/StateFlow;

    .line 135
    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v6

    invoke-static {v6}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_continueWatchingList:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 136
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_continueWatchingList:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->continueWatchingList:Lkotlinx/coroutines/flow/StateFlow;

    .line 139
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_currentTrack:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 140
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_currentTrack:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->currentTrack:Lkotlinx/coroutines/flow/StateFlow;

    .line 142
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPlayingMusic:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 143
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPlayingMusic:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isPlayingMusic:Lkotlinx/coroutines/flow/StateFlow;

    .line 145
    const/4 v6, 0x0

    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v6

    invoke-static {v6}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_musicProgressSec:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 146
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_musicProgressSec:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->musicProgressSec:Lkotlinx/coroutines/flow/StateFlow;

    .line 149
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activeTvVideo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 150
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activeTvVideo:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->activeTvVideo:Lkotlinx/coroutines/flow/StateFlow;

    .line 152
    invoke-static {v4}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 153
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->activePhotoIndex:Lkotlinx/coroutines/flow/StateFlow;

    .line 155
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPhotoSlideshowActive:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 156
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPhotoSlideshowActive:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isPhotoSlideshowActive:Lkotlinx/coroutines/flow/StateFlow;

    .line 158
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_downloadNotice:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 159
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_downloadNotice:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->downloadNotice:Lkotlinx/coroutines/flow/StateFlow;

    .line 167
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 168
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v6}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v6

    iput-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvConnected:Lkotlinx/coroutines/flow/StateFlow;

    .line 170
    const-string v6, ""

    invoke-static {v6}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnectedDeviceName:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 171
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnectedDeviceName:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvConnectedDeviceName:Lkotlinx/coroutines/flow/StateFlow;

    .line 173
    invoke-static {v6}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvHost:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 174
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvHost:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvHost:Lkotlinx/coroutines/flow/StateFlow;

    .line 176
    const/16 v8, 0x1f90

    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v8

    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPort:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 177
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPort:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvPort:Lkotlinx/coroutines/flow/StateFlow;

    .line 179
    invoke-static {v6}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvSessionToken:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 180
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvSessionToken:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvSessionToken:Lkotlinx/coroutines/flow/StateFlow;

    .line 182
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isConnectingTv:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 183
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isConnectingTv:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isConnectingTv:Lkotlinx/coroutines/flow/StateFlow;

    .line 185
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPairingError:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 186
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPairingError:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvPairingError:Lkotlinx/coroutines/flow/StateFlow;

    .line 189
    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v8

    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvMediaList:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 190
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvMediaList:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvMediaList:Lkotlinx/coroutines/flow/StateFlow;

    .line 193
    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v8

    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_discoveredPhones:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 194
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_discoveredPhones:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->discoveredPhones:Lkotlinx/coroutines/flow/StateFlow;

    .line 196
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDiscoveringPhones:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 197
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDiscoveringPhones:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isDiscoveringPhones:Lkotlinx/coroutines/flow/StateFlow;

    .line 200
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_incomingPairRequest:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 201
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_incomingPairRequest:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->incomingPairRequest:Lkotlinx/coroutines/flow/StateFlow;

    .line 203
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPairingWaitingApproval:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 204
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPairingWaitingApproval:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isPairingWaitingApproval:Lkotlinx/coroutines/flow/StateFlow;

    .line 206
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPairingApprovedAndConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 207
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPairingApprovedAndConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isPairingApprovedAndConnected:Lkotlinx/coroutines/flow/StateFlow;

    .line 209
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_pairingPhoneTarget:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 210
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_pairingPhoneTarget:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->pairingPhoneTarget:Lkotlinx/coroutines/flow/StateFlow;

    .line 212
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_pairNotificationMessage:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 213
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_pairNotificationMessage:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->pairNotificationMessage:Lkotlinx/coroutines/flow/StateFlow;

    .line 216
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v8

    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvOverscanPadding:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 217
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvOverscanPadding:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvOverscanPadding:Lkotlinx/coroutines/flow/StateFlow;

    .line 219
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v8

    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvAudioBoost:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 220
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvAudioBoost:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvAudioBoost:Lkotlinx/coroutines/flow/StateFlow;

    .line 222
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v8

    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvKeepScreenOn:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 223
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvKeepScreenOn:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v8}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvKeepScreenOn:Lkotlinx/coroutines/flow/StateFlow;

    .line 225
    invoke-static {v4}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvVideoResizeMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 226
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvVideoResizeMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvVideoResizeMode:Lkotlinx/coroutines/flow/StateFlow;

    .line 228
    const-string v4, "Standard (3s)"

    invoke-static {v4}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvBufferAheadMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 229
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvBufferAheadMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvBufferAheadMode:Lkotlinx/coroutines/flow/StateFlow;

    .line 248
    const-string v4, "https://www.google.com"

    invoke-static {v4}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_browserUrl:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 249
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_browserUrl:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->browserUrl:Lkotlinx/coroutines/flow/StateFlow;

    .line 251
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v4

    invoke-static {v4}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isVpnShieldEnabled:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 252
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isVpnShieldEnabled:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isVpnShieldEnabled:Lkotlinx/coroutines/flow/StateFlow;

    .line 254
    const-string v4, "Auto (Lowest Latency)"

    invoke-static {v4}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnServerLocation:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 255
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnServerLocation:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->vpnServerLocation:Lkotlinx/coroutines/flow/StateFlow;

    .line 257
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v4

    invoke-static {v4}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDesktopMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 258
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDesktopMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isDesktopMode:Lkotlinx/coroutines/flow/StateFlow;

    .line 260
    new-instance v8, Lcom/example/localcast/model/VpnState;

    const/16 v19, 0xf6

    const/16 v20, 0x0

    const/4 v9, 0x1

    const/4 v10, 0x0

    const/4 v11, 0x0

    const-wide/32 v12, 0x118c300

    const-wide/16 v14, 0x0

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    invoke-direct/range {v8 .. v20}, Lcom/example/localcast/model/VpnState;-><init>(ZZLcom/example/localcast/model/VpnServer;JJZZLjava/lang/String;ILkotlin/jvm/internal/DefaultConstructorMarker;)V

    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 261
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->vpnState:Lkotlinx/coroutines/flow/StateFlow;

    .line 263
    new-instance v8, Lcom/example/localcast/model/WifiState;

    const/16 v24, 0x7fff

    const/16 v25, 0x0

    const/4 v9, 0x0

    const/4 v10, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    const/4 v15, 0x0

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    const/16 v20, 0x0

    const/16 v21, 0x0

    const/16 v22, 0x0

    const/16 v23, 0x0

    invoke-direct/range {v8 .. v25}, Lcom/example/localcast/model/WifiState;-><init>(Ljava/lang/String;Ljava/lang/String;IILjava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZFFIIILkotlin/jvm/internal/DefaultConstructorMarker;)V

    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_wifiState:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 264
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_wifiState:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->wifiState:Lkotlinx/coroutines/flow/StateFlow;

    .line 269
    nop

    .line 270
    invoke-direct {v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->startVpnSimulation()V

    .line 271
    invoke-virtual {v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->refreshWifiState()V

    .line 272
    nop

    .line 408
    nop

    .line 409
    new-instance v8, Lcom/example/localcast/model/NetworkDiagnosticsInfo;

    .line 410
    nop

    .line 411
    nop

    .line 412
    nop

    .line 413
    nop

    .line 414
    nop

    .line 415
    nop

    .line 416
    nop

    .line 417
    nop

    .line 409
    nop

    .line 419
    const/4 v4, 0x6

    new-array v4, v4, [Ljava/lang/String;

    const-string v9, "Phone IP: 192.168.43.1:8080"

    aput-object v9, v4, v3

    .line 420
    const-string v9, "Latency: 12 ms"

    aput-object v9, v4, v2

    .line 419
    nop

    .line 421
    const-string v9, "Pairing Status: Connected"

    const/4 v10, 0x2

    aput-object v9, v4, v10

    .line 419
    nop

    .line 422
    const-string v9, "Server: 1.12+"

    const/4 v10, 0x3

    aput-object v9, v4, v10

    .line 419
    nop

    .line 423
    const-string v9, "Kotlin Capability: 1.74s"

    const/4 v10, 0x4

    aput-object v9, v4, v10

    .line 419
    nop

    .line 424
    const-string v9, "Range Support: True"

    const/4 v10, 0x5

    aput-object v9, v4, v10

    .line 419
    nop

    .line 418
    invoke-static {v4}, Lkotlin/collections/CollectionsKt;->listOf([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v19

    .line 409
    const/16 v20, 0x100

    const/16 v21, 0x0

    const/16 v12, 0x1f90

    const/4 v13, 0x1

    const/4 v15, 0x1

    const-wide/16 v16, 0xc

    const/16 v18, 0x0

    const-string v9, "Connected"

    const-string v10, "wlan0 (Local Hotspot)"

    const-string v11, "192.168.43.1"

    const-string v14, "Connected"

    invoke-direct/range {v8 .. v21}, Lcom/example/localcast/model/NetworkDiagnosticsInfo;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZLjava/lang/String;ZJLjava/lang/String;Ljava/util/List;ILkotlin/jvm/internal/DefaultConstructorMarker;)V

    .line 408
    invoke-static {v8}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_diagnostics:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 428
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_diagnostics:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v4}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    iput-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->diagnostics:Lkotlinx/coroutines/flow/StateFlow;

    .line 433
    nop

    .line 434
    new-instance v8, Lcom/example/localcast/network/LocalNanoHttpServer;

    .line 435
    move-object v9, v1

    check-cast v9, Landroid/content/Context;

    .line 436
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lcom/example/localcast/model/ServerInfo;

    invoke-virtual {v4}, Lcom/example/localcast/model/ServerInfo;->getPort()I

    move-result v10

    .line 434
    nop

    .line 437
    new-instance v12, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda1;

    invoke-direct {v12, v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;)V

    .line 442
    new-instance v13, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda2;

    invoke-direct {v13, v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda2;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;)V

    .line 434
    const/4 v14, 0x4

    const/4 v15, 0x0

    const/4 v11, 0x0

    :try_start_srv
    invoke-direct/range {v8 .. v15}, Lcom/example/localcast/network/LocalNanoHttpServer;-><init>(Landroid/content/Context;ILcom/example/localcast/pairing/PairingService;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;ILkotlin/jvm/internal/DefaultConstructorMarker;)V

    iput-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    .line 448
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    if-eqz v4, :cond_srv

    new-instance v8, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda3;

    invoke-direct {v8, v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda3;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;)V

    invoke-virtual {v4, v8}, Lcom/example/localcast/network/LocalNanoHttpServer;->setOnIncomingPairRequest(Lkotlin/jvm/functions/Function1;)V
    :try_end_srv
    .catch Ljava/lang/Throwable; {:try_start_srv .. :try_end_srv} :catch_srv

    :cond_srv
    goto :goto_srv

    :catch_srv
    move-exception v4

    const-string v8, "LocalCastVM"

    const-string v11, "Safe catch: LocalNanoHttpServer init"

    invoke-static {v8, v11, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    :goto_srv

    .line 453
    move-object v4, v0

    check-cast v4, Landroidx/lifecycle/ViewModel;

    invoke-static {v4}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v8

    new-instance v4, Lcom/example/localcast/viewmodel/LocalCastViewModel$4;

    invoke-direct {v4, v0, v7}, Lcom/example/localcast/viewmodel/LocalCastViewModel$4;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v11, v4

    check-cast v11, Lkotlin/jvm/functions/Function2;

    const/4 v12, 0x3

    const/4 v13, 0x0

    const/4 v9, 0x0

    const/4 v10, 0x0

    invoke-static/range {v8 .. v13}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 460
    move-object v4, v0

    check-cast v4, Landroidx/lifecycle/ViewModel;

    invoke-static {v4}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v8

    new-instance v4, Lcom/example/localcast/viewmodel/LocalCastViewModel$5;

    invoke-direct {v4, v0, v7}, Lcom/example/localcast/viewmodel/LocalCastViewModel$5;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v11, v4

    check-cast v11, Lkotlin/jvm/functions/Function2;

    invoke-static/range {v8 .. v13}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 468
    move-object v4, v0

    check-cast v4, Landroidx/lifecycle/ViewModel;

    invoke-static {v4}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v8

    invoke-static {}, Lkotlinx/coroutines/Dispatchers;->getIO()Lkotlinx/coroutines/CoroutineDispatcher;

    move-result-object v4

    move-object v9, v4

    check-cast v9, Lkotlin/coroutines/CoroutineContext;

    new-instance v4, Lcom/example/localcast/viewmodel/LocalCastViewModel$6;

    invoke-direct {v4, v0, v7}, Lcom/example/localcast/viewmodel/LocalCastViewModel$6;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v11, v4

    check-cast v11, Lkotlin/jvm/functions/Function2;

    const/4 v12, 0x2

    invoke-static/range {v8 .. v13}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 478
    :try_start_bg
    sget-object v4, Lcom/example/localcast/remote/LocalCastTvBackgroundService;->Companion:Lcom/example/localcast/remote/LocalCastTvBackgroundService$Companion;

    new-instance v8, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda4;

    invoke-direct {v8, v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda4;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;)V

    invoke-virtual {v4, v8}, Lcom/example/localcast/remote/LocalCastTvBackgroundService$Companion;->setOnCommandListener(Lkotlin/jvm/functions/Function1;)V
    :try_end_bg
    .catch Ljava/lang/Throwable; {:try_start_bg .. :try_end_bg} :catch_bg

    goto :goto_bg

    :catch_bg
    move-exception v4

    const-string v8, "LocalCastVM"

    const-string v11, "Safe catch: LocalCastTvBackgroundService listener"

    invoke-static {v8, v11, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    :goto_bg

    .line 481
    nop

    .line 485
    iget-boolean v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isRoleConfigured:Z

    xor-int/2addr v2, v4

    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v2

    invoke-static {v2}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 486
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/StateFlow;

    .line 996
    sget-object v2, Lcom/example/localcast/viewmodel/TvScreen;->VIDEOS:Lcom/example/localcast/viewmodel/TvScreen;

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->previousTvScreen:Lcom/example/localcast/viewmodel/TvScreen;

    .line 1108
    new-instance v2, Lcom/example/localcast/remote/TvRemoteClient;

    invoke-direct {v2}, Lcom/example/localcast/remote/TvRemoteClient;-><init>()V

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvRemoteClient:Lcom/example/localcast/remote/TvRemoteClient;

    .line 1110
    invoke-static {v6}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_targetTvIp:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 1111
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_targetTvIp:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->targetTvIp:Lkotlinx/coroutines/flow/StateFlow;

    .line 1113
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_remoteLatency:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 1114
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_remoteLatency:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->remoteLatency:Lkotlinx/coroutines/flow/StateFlow;

    .line 1116
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvStatusInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 1117
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvStatusInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvStatusInfo:Lkotlinx/coroutines/flow/StateFlow;

    .line 1119
    invoke-static {v7}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_lastTvRemoteCommandReceived:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 1120
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_lastTvRemoteCommandReceived:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->lastTvRemoteCommandReceived:Lkotlinx/coroutines/flow/StateFlow;

    .line 1123
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvBatteryOptIgnored:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 1124
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvBatteryOptIgnored:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isTvBatteryOptIgnored:Lkotlinx/coroutines/flow/StateFlow;

    .line 1126
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvAccessibilityEnabled:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 1127
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvAccessibilityEnabled:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isTvAccessibilityEnabled:Lkotlinx/coroutines/flow/StateFlow;

    .line 1129
    invoke-static {v5}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 1130
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/StateFlow;

    .line 1132
    const/16 v2, 0x40

    const/4 v4, 0x5

    invoke-static {v3, v2, v7, v4, v7}, Lkotlinx/coroutines/flow/SharedFlowKt;->MutableSharedFlow$default(IILkotlinx/coroutines/channels/BufferOverflow;ILjava/lang/Object;)Lkotlinx/coroutines/flow/MutableSharedFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_remoteKeyEventFlow:Lkotlinx/coroutines/flow/MutableSharedFlow;

    .line 1133
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_remoteKeyEventFlow:Lkotlinx/coroutines/flow/MutableSharedFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asSharedFlow(Lkotlinx/coroutines/flow/MutableSharedFlow;)Lkotlinx/coroutines/flow/SharedFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->remoteKeyEventFlow:Lkotlinx/coroutines/flow/SharedFlow;

    .line 1326
    nop

    .line 1327
    new-instance v3, Lcom/example/localcast/viewmodel/GamepadCustomization;

    .line 1328
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    const-string v4, "gamepad_overall_scale"

    const/high16 v5, 0x3f800000    # 1.0f

    invoke-interface {v2, v4, v5}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v4

    .line 1329
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    const-string v6, "gamepad_vertical_offset"

    const/4 v7, 0x0

    invoke-interface {v2, v6, v7}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v2

    .line 1330
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    const-string v7, "gamepad_dpad_scale"

    invoke-interface {v6, v7, v5}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v6

    .line 1331
    iget-object v7, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    const-string v8, "gamepad_action_scale"

    invoke-interface {v7, v8, v5}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v7

    .line 1332
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    const-string v9, "gamepad_stick_scale"

    invoke-interface {v8, v9, v5}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result v8

    .line 1327
    move v5, v2

    invoke-direct/range {v3 .. v8}, Lcom/example/localcast/viewmodel/GamepadCustomization;-><init>(FFFFF)V

    .line 1326
    invoke-static {v3}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_gamepadCustomization:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 1335
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_gamepadCustomization:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v2

    iput-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->gamepadCustomization:Lkotlinx/coroutines/flow/StateFlow;

    .line 84
    return-void
.end method

.method static final _init_$lambda$13(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lcom/example/localcast/model/ConnectedClient;)Lkotlin/Unit;
    .locals 20
    .param p0, "this$0"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;
    .param p1, "client"    # Lcom/example/localcast/model/ConnectedClient;

    move-object/from16 v0, p1

    const-string v1, "client"

    invoke-static {v0, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 438
    move-object/from16 v1, p0

    iget-object v2, v1, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v2, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v3, 0x0

    .line 1492
    .local v3, "$i$f$update\\1\\438":I
    :goto_0
    nop

    .line 1493
    invoke-interface {v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v4

    .line 1494
    .local v4, "prevValue\\1":Ljava/lang/Object;
    move-object v5, v4

    check-cast v5, Lcom/example/localcast/model/ServerInfo;

    .local v5, "info\\2":Lcom/example/localcast/model/ServerInfo;
    const/16 v19, 0x0

    .line 439
    .local v19, "$i$a$-update-LocalCastViewModel$1$1\\2\\1494\\0":I
    invoke-virtual {v5}, Lcom/example/localcast/model/ServerInfo;->getConnectedClients()Ljava/util/List;

    move-result-object v6

    check-cast v6, Ljava/lang/Iterable;

    .local v6, "$this$filter\\3":Ljava/lang/Iterable;
    const/4 v7, 0x0

    .line 1495
    .local v7, "$i$f$filter\\3\\439":I
    new-instance v8, Ljava/util/ArrayList;

    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    check-cast v8, Ljava/util/Collection;

    .local v8, "destination\\4":Ljava/util/Collection;
    move-object v9, v6

    .local v9, "$this$filterTo\\4":Ljava/lang/Iterable;
    const/4 v10, 0x0

    .line 1496
    .local v10, "$i$f$filterTo\\4\\1495":I
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :goto_1
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_1

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    .local v12, "element\\4":Ljava/lang/Object;
    move-object v13, v12

    check-cast v13, Lcom/example/localcast/model/ConnectedClient;

    .local v13, "it\\5":Lcom/example/localcast/model/ConnectedClient;
    const/4 v14, 0x0

    .line 439
    .local v14, "$i$a$-filter-LocalCastViewModel$1$1$1\\5\\1496\\2":I
    invoke-virtual {v13}, Lcom/example/localcast/model/ConnectedClient;->getId()Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v0}, Lcom/example/localcast/model/ConnectedClient;->getId()Ljava/lang/String;

    move-result-object v1

    invoke-static {v15, v1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v1

    .line 1496
    .end local v13    # "it\\5":Lcom/example/localcast/model/ConnectedClient;
    .end local v14    # "$i$a$-filter-LocalCastViewModel$1$1$1\\5\\1496\\2":I
    if-nez v1, :cond_0

    invoke-interface {v8, v12}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    :cond_0
    move-object/from16 v1, p0

    goto :goto_1

    .line 1497
    .end local v12    # "element\\4":Ljava/lang/Object;
    :cond_1
    nop

    .end local v8    # "destination\\4":Ljava/util/Collection;
    .end local v9    # "$this$filterTo\\4":Ljava/lang/Iterable;
    .end local v10    # "$i$f$filterTo\\4\\1495":I
    move-object v1, v8

    check-cast v1, Ljava/util/List;

    .line 1495
    nop

    .end local v6    # "$this$filter\\3":Ljava/lang/Iterable;
    .end local v7    # "$i$f$filter\\3\\439":I
    check-cast v1, Ljava/util/Collection;

    .line 439
    invoke-static {v1, v0}, Lkotlin/collections/CollectionsKt;->plus(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    move-result-object v13

    const/16 v17, 0x77f

    const/16 v18, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const/4 v8, 0x0

    const/4 v9, 0x0

    const/4 v10, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v14, 0x0

    const/4 v15, 0x0

    const/16 v16, 0x0

    invoke-static/range {v5 .. v18}, Lcom/example/localcast/model/ServerInfo;->copy$default(Lcom/example/localcast/model/ServerInfo;Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/ServerInfo;

    move-result-object v1

    .line 1494
    .end local v5    # "info\\2":Lcom/example/localcast/model/ServerInfo;
    .end local v19    # "$i$a$-update-LocalCastViewModel$1$1\\2\\1494\\0":I
    nop

    .line 1498
    .local v1, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v2, v4, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_2

    .line 1499
    nop

    .line 441
    .end local v1    # "nextValue\\1":Ljava/lang/Object;
    .end local v2    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v3    # "$i$f$update\\1\\438":I
    .end local v4    # "prevValue\\1":Ljava/lang/Object;
    sget-object v1, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v1

    .line 1498
    .restart local v1    # "nextValue\\1":Ljava/lang/Object;
    .restart local v2    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .restart local v3    # "$i$f$update\\1\\438":I
    .restart local v4    # "prevValue\\1":Ljava/lang/Object;
    :cond_2
    move-object/from16 v1, p0

    goto :goto_0
.end method

.method static final _init_$lambda$16(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;)Lkotlin/Unit;
    .locals 20
    .param p0, "this$0"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;
    .param p1, "clientId"    # Ljava/lang/String;

    move-object/from16 v0, p1

    const-string v1, "clientId"

    invoke-static {v0, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 443
    move-object/from16 v1, p0

    iget-object v2, v1, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v2, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v3, 0x0

    .line 1500
    .local v3, "$i$f$update\\1\\443":I
    :cond_0
    nop

    .line 1501
    invoke-interface {v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v4

    .line 1502
    .local v4, "prevValue\\1":Ljava/lang/Object;
    move-object v5, v4

    check-cast v5, Lcom/example/localcast/model/ServerInfo;

    .local v5, "info\\2":Lcom/example/localcast/model/ServerInfo;
    const/16 v19, 0x0

    .line 444
    .local v19, "$i$a$-update-LocalCastViewModel$2$1\\2\\1502\\0":I
    invoke-virtual {v5}, Lcom/example/localcast/model/ServerInfo;->getConnectedClients()Ljava/util/List;

    move-result-object v6

    check-cast v6, Ljava/lang/Iterable;

    .local v6, "$this$filter\\3":Ljava/lang/Iterable;
    const/4 v7, 0x0

    .line 1503
    .local v7, "$i$f$filter\\3\\444":I
    new-instance v8, Ljava/util/ArrayList;

    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    check-cast v8, Ljava/util/Collection;

    .local v8, "destination\\4":Ljava/util/Collection;
    move-object v9, v6

    .local v9, "$this$filterTo\\4":Ljava/lang/Iterable;
    const/4 v10, 0x0

    .line 1504
    .local v10, "$i$f$filterTo\\4\\1503":I
    invoke-interface {v9}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v11

    :cond_1
    :goto_0
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_2

    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    .local v12, "element\\4":Ljava/lang/Object;
    move-object v13, v12

    check-cast v13, Lcom/example/localcast/model/ConnectedClient;

    .local v13, "it\\5":Lcom/example/localcast/model/ConnectedClient;
    const/4 v14, 0x0

    .line 444
    .local v14, "$i$a$-filter-LocalCastViewModel$2$1$1\\5\\1504\\2":I
    invoke-virtual {v13}, Lcom/example/localcast/model/ConnectedClient;->getId()Ljava/lang/String;

    move-result-object v15

    invoke-static {v15, v0}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v15

    .line 1504
    .end local v13    # "it\\5":Lcom/example/localcast/model/ConnectedClient;
    .end local v14    # "$i$a$-filter-LocalCastViewModel$2$1$1\\5\\1504\\2":I
    if-nez v15, :cond_1

    invoke-interface {v8, v12}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 1505
    .end local v12    # "element\\4":Ljava/lang/Object;
    :cond_2
    nop

    .end local v8    # "destination\\4":Ljava/util/Collection;
    .end local v9    # "$this$filterTo\\4":Ljava/lang/Iterable;
    .end local v10    # "$i$f$filterTo\\4\\1503":I
    move-object v13, v8

    check-cast v13, Ljava/util/List;

    .line 1503
    nop

    .line 444
    .end local v6    # "$this$filter\\3":Ljava/lang/Iterable;
    .end local v7    # "$i$f$filter\\3\\444":I
    const/16 v17, 0x77f

    const/16 v18, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const/4 v8, 0x0

    const/4 v9, 0x0

    const/4 v10, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v14, 0x0

    const/4 v15, 0x0

    const/16 v16, 0x0

    invoke-static/range {v5 .. v18}, Lcom/example/localcast/model/ServerInfo;->copy$default(Lcom/example/localcast/model/ServerInfo;Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/ServerInfo;

    move-result-object v5

    .line 1502
    .end local v5    # "info\\2":Lcom/example/localcast/model/ServerInfo;
    .end local v19    # "$i$a$-update-LocalCastViewModel$2$1\\2\\1502\\0":I
    nop

    .line 1506
    .local v5, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v2, v4, v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_0

    .line 1507
    nop

    .line 446
    .end local v2    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v3    # "$i$f$update\\1\\443":I
    .end local v4    # "prevValue\\1":Ljava/lang/Object;
    .end local v5    # "nextValue\\1":Ljava/lang/Object;
    sget-object v2, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v2
.end method

.method static final _init_$lambda$17(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lcom/example/localcast/model/IncomingPairRequest;)Lkotlin/Unit;
    .locals 1
    .param p0, "this$0"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;
    .param p1, "req"    # Lcom/example/localcast/model/IncomingPairRequest;

    const-string v0, "req"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 449
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_incomingPairRequest:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 450
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method static final _init_$lambda$18(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lcom/example/localcast/remote/TvRemoteCommand;)Lkotlin/Unit;
    .locals 1
    .param p0, "this$0"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;
    .param p1, "cmd"    # Lcom/example/localcast/remote/TvRemoteCommand;

    const-string v0, "cmd"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 479
    invoke-virtual {p0, p1}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->onTvRemoteCommand(Lcom/example/localcast/remote/TvRemoteCommand;)V

    .line 480
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method public static final synthetic access$getClient$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lcom/example/localcast/network/LocalCastClient;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->client:Lcom/example/localcast/network/LocalCastClient;

    return-object v0
.end method

.method public static final synthetic access$getDatabase$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lcom/example/localcast/storage/db/AppDatabase;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->database:Lcom/example/localcast/storage/db/AppDatabase;

    return-object v0
.end method

.method public static final synthetic access$getRepository$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lcom/example/localcast/storage/MediaRepository;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    return-object v0
.end method

.method public static final synthetic access$getServer$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lcom/example/localcast/network/LocalNanoHttpServer;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    return-object v0
.end method

.method public static final synthetic access$get_activeTvVideo$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activeTvVideo:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_continueWatchingList$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_continueWatchingList:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_currentTrack$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_currentTrack:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_diagnostics$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_diagnostics:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_discoveredPhones$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_discoveredPhones:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_downloadNotice$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_downloadNotice:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_isConnectingTv$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isConnectingTv:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_isDiscoveringPhones$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDiscoveringPhones:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_isPairingApprovedAndConnected$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPairingApprovedAndConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_isPairingWaitingApproval$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPairingWaitingApproval:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_isPhotoSlideshowActive$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPhotoSlideshowActive:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_isPlayingMusic$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPlayingMusic:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_musicProgressSec$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_musicProgressSec:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_pairingPhoneTarget$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_pairingPhoneTarget:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_playbackHistory$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_remoteKeyEventFlow$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableSharedFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_remoteKeyEventFlow:Lkotlinx/coroutines/flow/MutableSharedFlow;

    return-object v0
.end method

.method public static final synthetic access$get_remoteLatency$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_remoteLatency:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_serverInfo$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvConnected$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvConnectedDeviceName$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnectedDeviceName:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvHost$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvHost:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvMediaList$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvMediaList:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvPairingError$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPairingError:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvPort$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPort:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvScreen$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvSessionToken$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvSessionToken:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_tvStatusInfo$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvStatusInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_vpnState$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_wifiState$p(Lcom/example/localcast/viewmodel/LocalCastViewModel;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_wifiState:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$startVpnSimulation(Lcom/example/localcast/viewmodel/LocalCastViewModel;)V
    .locals 0
    .param p0, "$this"    # Lcom/example/localcast/viewmodel/LocalCastViewModel;

    .line 84
    invoke-direct {p0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->startVpnSimulation()V

    return-void
.end method

.method public static synthetic addPickedFile$default(Lcom/example/localcast/viewmodel/LocalCastViewModel;Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;JJILjava/lang/Object;)V
    .locals 10

    .line 539
    and-int/lit8 v0, p8, 0x10

    if-eqz v0, :cond_0

    const-wide/16 v0, 0x0

    move-wide v8, v0

    goto :goto_0

    :cond_0
    move-wide/from16 v8, p6

    :goto_0
    move-object v2, p0

    move-object v3, p1

    move-object v4, p2

    move-object v5, p3

    move-wide v6, p4

    invoke-virtual/range {v2 .. v9}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->addPickedFile(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;JJ)V

    return-void
.end method

.method public static synthetic connectTvDirectly$default(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;ILjava/lang/String;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)V
    .locals 6

    .line 819
    and-int/lit8 p7, p6, 0x8

    if-eqz p7, :cond_0

    .line 823
    new-instance p4, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda7;

    invoke-direct {p4}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda7;-><init>()V

    move-object v4, p4

    goto :goto_0

    .line 819
    :cond_0
    move-object v4, p4

    :goto_0
    and-int/lit8 p4, p6, 0x10

    if-eqz p4, :cond_1

    .line 824
    new-instance p5, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda8;

    invoke-direct {p5}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda8;-><init>()V

    move-object v5, p5

    goto :goto_1

    .line 819
    :cond_1
    move-object v5, p5

    :goto_1
    move-object v0, p0

    move-object v1, p1

    move v2, p2

    move-object v3, p3

    invoke-virtual/range {v0 .. v5}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->connectTvDirectly(Ljava/lang/String;ILjava/lang/String;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;)V

    return-void
.end method

.method static final connectTvDirectly$lambda$33()Lkotlin/Unit;
    .locals 1

    .line 823
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method static final connectTvDirectly$lambda$34(Ljava/lang/String;)Lkotlin/Unit;
    .locals 1
    .param p0, "it"    # Ljava/lang/String;

    const-string v0, "it"

    invoke-static {p0, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 824
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method public static synthetic downloadTvFile$default(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lcom/example/localcast/model/MediaItem;Ljava/lang/String;ILjava/lang/Object;)V
    .locals 0

    .line 1031
    and-int/lit8 p3, p3, 0x2

    if-eqz p3, :cond_0

    const/4 p2, 0x0

    :cond_0
    invoke-virtual {p0, p1, p2}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->downloadTvFile(Lcom/example/localcast/model/MediaItem;Ljava/lang/String;)V

    return-void
.end method

.method public static synthetic playContinueWatching$default(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lcom/example/localcast/model/PlaybackProgress;Lkotlin/jvm/functions/Function0;ILjava/lang/Object;)V
    .locals 0

    .line 959
    and-int/lit8 p3, p3, 0x2

    if-eqz p3, :cond_0

    new-instance p2, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda0;

    invoke-direct {p2}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda0;-><init>()V

    :cond_0
    invoke-virtual {p0, p1, p2}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->playContinueWatching(Lcom/example/localcast/model/PlaybackProgress;Lkotlin/jvm/functions/Function0;)V

    return-void
.end method

.method static final playContinueWatching$lambda$43()Lkotlin/Unit;
    .locals 1

    .line 959
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method public static synthetic requestOneClickPairing$default(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lcom/example/localcast/network/DiscoveredServer;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)V
    .locals 0

    .line 727
    and-int/lit8 p5, p4, 0x2

    if-eqz p5, :cond_0

    .line 729
    new-instance p2, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda5;

    invoke-direct {p2}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda5;-><init>()V

    .line 727
    :cond_0
    and-int/lit8 p4, p4, 0x4

    if-eqz p4, :cond_1

    .line 730
    new-instance p3, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda6;

    invoke-direct {p3}, Lcom/example/localcast/viewmodel/LocalCastViewModel$$ExternalSyntheticLambda6;-><init>()V

    .line 727
    :cond_1
    invoke-virtual {p0, p1, p2, p3}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->requestOneClickPairing(Lcom/example/localcast/network/DiscoveredServer;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;)V

    return-void
.end method

.method static final requestOneClickPairing$lambda$31()Lkotlin/Unit;
    .locals 1

    .line 729
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method static final requestOneClickPairing$lambda$32(Ljava/lang/String;)Lkotlin/Unit;
    .locals 1
    .param p0, "it"    # Ljava/lang/String;

    const-string v0, "it"

    invoke-static {p0, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 730
    sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;

    return-object v0
.end method

.method public static synthetic sendRemoteCommand$default(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;Lcom/example/localcast/remote/TvRemoteAction;Ljava/lang/String;FFFFLjava/lang/String;ILjava/lang/Object;)V
    .locals 2

    .line 1139
    and-int/lit8 p10, p9, 0x4

    const-string v0, ""

    if-eqz p10, :cond_0

    .line 1142
    move-object p3, v0

    .line 1139
    :cond_0
    and-int/lit8 p10, p9, 0x8

    const/4 v1, 0x0

    if-eqz p10, :cond_1

    .line 1143
    move p4, v1

    .line 1139
    :cond_1
    and-int/lit8 p10, p9, 0x10

    if-eqz p10, :cond_2

    .line 1144
    move p5, v1

    .line 1139
    :cond_2
    and-int/lit8 p10, p9, 0x20

    if-eqz p10, :cond_3

    .line 1145
    move p6, v1

    .line 1139
    :cond_3
    and-int/lit8 p10, p9, 0x40

    if-eqz p10, :cond_4

    .line 1146
    move p7, v1

    .line 1139
    :cond_4
    and-int/lit16 p9, p9, 0x80

    if-eqz p9, :cond_5

    .line 1147
    move-object p8, v0

    .line 1139
    :cond_5
    invoke-virtual/range {p0 .. p8}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->sendRemoteCommand(Ljava/lang/String;Lcom/example/localcast/remote/TvRemoteAction;Ljava/lang/String;FFFFLjava/lang/String;)V

    return-void
.end method

.method private final startMusicTimer()V
    .locals 8

    .line 660
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->musicJob:Lkotlinx/coroutines/Job;

    const/4 v1, 0x0

    if-eqz v0, :cond_0

    const/4 v2, 0x1

    invoke-static {v0, v1, v2, v1}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 661
    :cond_0
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v2

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$startMusicTimer$1;

    invoke-direct {v0, p0, v1}, Lcom/example/localcast/viewmodel/LocalCastViewModel$startMusicTimer$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v5, v0

    check-cast v5, Lkotlin/jvm/functions/Function2;

    const/4 v6, 0x3

    const/4 v7, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    invoke-static/range {v2 .. v7}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->musicJob:Lkotlinx/coroutines/Job;

    .line 672
    return-void
.end method

.method private final startVpnSimulation()V
    .locals 8

    .line 329
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->vpnJob:Lkotlinx/coroutines/Job;

    const/4 v1, 0x0

    if-eqz v0, :cond_0

    const/4 v2, 0x1

    invoke-static {v0, v1, v2, v1}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 330
    :cond_0
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v2

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$startVpnSimulation$1;

    invoke-direct {v0, p0, v1}, Lcom/example/localcast/viewmodel/LocalCastViewModel$startVpnSimulation$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v5, v0

    check-cast v5, Lkotlin/jvm/functions/Function2;

    const/4 v6, 0x3

    const/4 v7, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    invoke-static/range {v2 .. v7}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->vpnJob:Lkotlinx/coroutines/Job;

    .line 341
    return-void
.end method

.method public static synthetic toggleVpnShield$default(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/Boolean;ILjava/lang/Object;)V
    .locals 0

    .line 284
    and-int/lit8 p2, p2, 0x1

    if-eqz p2, :cond_0

    const/4 p1, 0x0

    :cond_0
    invoke-virtual {p0, p1}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->toggleVpnShield(Ljava/lang/Boolean;)V

    return-void
.end method


# virtual methods
.method public final acceptPairRequest(Lcom/example/localcast/model/IncomingPairRequest;)V
    .locals 5
    .param p1, "request"    # Lcom/example/localcast/model/IncomingPairRequest;

    const-string v0, "request"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 710
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {p1}, Lcom/example/localcast/model/IncomingPairRequest;->getRequestId()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Lcom/example/localcast/network/LocalNanoHttpServer;->approvePairRequest(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    invoke-virtual {p0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->getApplication()Landroid/app/Application;

    move-result-object v1

    invoke-virtual {p1}, Lcom/example/localcast/model/IncomingPairRequest;->getClientName()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {p1}, Lcom/example/localcast/model/IncomingPairRequest;->getClientIp()Ljava/lang/String;

    move-result-object v3

    invoke-static {v1, v2, v3}, Lcom/example/localcast/util/TrustedDeviceHelper;->saveTrustedDevice(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V

    .line 711
    .local v0, "token":Ljava/lang/String;
    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_incomingPairRequest:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v2, 0x0

    invoke-interface {v1, v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 712
    if-eqz v0, :cond_0

    .line 713
    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_pairNotificationMessage:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-virtual {p1}, Lcom/example/localcast/model/IncomingPairRequest;->getClientName()Ljava/lang/String;

    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;

    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "\u2713 Connected to "

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, "!"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-interface {v1, v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 715
    :cond_0
    return-void
.end method

.method public final addPickedFile(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;JJ)V
    .locals 11
    .param p1, "uri"    # Landroid/net/Uri;
    .param p2, "mimeType"    # Ljava/lang/String;
    .param p3, "name"    # Ljava/lang/String;
    .param p4, "sizeBytes"    # J
    .param p6, "durationMs"    # J

    const-string v0, "uri"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "mimeType"

    invoke-static {p2, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "name"

    invoke-static {p3, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 540
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v0

    new-instance v1, Lcom/example/localcast/viewmodel/LocalCastViewModel$addPickedFile$1;

    const/4 v10, 0x0

    move-object v2, p0

    move-object v3, p1

    move-object v4, p2

    move-object v5, p3

    move-wide v6, p4

    move-wide/from16 v8, p6

    invoke-direct/range {v1 .. v10}, Lcom/example/localcast/viewmodel/LocalCastViewModel$addPickedFile$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;JJLkotlin/coroutines/Continuation;)V

    move-object v4, v1

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v2, 0x0

    const/4 v3, 0x0

    move-object v1, v0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 552
    return-void
.end method

.method public final addSafFolder(Landroid/net/Uri;Ljava/lang/String;)V
    .locals 1
    .param p1, "uri"    # Landroid/net/Uri;
    .param p2, "name"    # Ljava/lang/String;

    const-string v0, "uri"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "name"

    invoke-static {p2, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 600
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v0, p1, p2}, Lcom/example/localcast/storage/MediaRepository;->addSafAuthorizedFolder(Landroid/net/Uri;Ljava/lang/String;)V

    .line 601
    return-void
.end method

.method public final cancelPairingApprovalWait()V
    .locals 2

    .line 799
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPairingWaitingApproval:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 800
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPairingApprovedAndConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 801
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_pairingPhoneTarget:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 802
    return-void
.end method

.method public final checkTvBackgroundPermissions(Landroid/content/Context;)V
    .locals 2
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1303
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvBatteryOptIgnored:Lkotlinx/coroutines/flow/MutableStateFlow;

    sget-object v1, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->INSTANCE:Lcom/example/localcast/remote/TvBackgroundPermissionManager;

    invoke-virtual {v1, p1}, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->isBatteryOptimizationIgnored(Landroid/content/Context;)Z

    move-result v1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 1304
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvAccessibilityEnabled:Lkotlinx/coroutines/flow/MutableStateFlow;

    sget-object v1, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->INSTANCE:Lcom/example/localcast/remote/TvBackgroundPermissionManager;

    invoke-virtual {v1, p1}, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->isAccessibilityServiceEnabled(Landroid/content/Context;)Z

    move-result v1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 1305
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/MutableStateFlow;

    sget-object v1, Lcom/example/localcast/remote/LocalCastTvBackgroundService;->Companion:Lcom/example/localcast/remote/LocalCastTvBackgroundService$Companion;

    invoke-virtual {v1}, Lcom/example/localcast/remote/LocalCastTvBackgroundService$Companion;->getInstance()Lcom/example/localcast/remote/LocalCastTvBackgroundService;

    move-result-object v1

    if-eqz v1, :cond_0

    const/4 v1, 0x1

    goto :goto_0

    :cond_0
    const/4 v1, 0x0

    :goto_0
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 1306
    return-void
.end method

.method public final checkTvStatus()V
    .locals 8

    .line 1181
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_targetTvIp:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_0

    .line 1380
    const/4 v0, 0x0

    .line 1181
    .local v0, "$i$a$-ifBlank-LocalCastViewModel$checkTvStatus$target$1\\1\\1181\\0":I
    nop

    .end local v0    # "$i$a$-ifBlank-LocalCastViewModel$checkTvStatus$target$1\\1\\1181\\0":I
    const-string v0, "127.0.0.1"

    :cond_0
    check-cast v0, Ljava/lang/String;

    .line 1182
    .local v0, "target":Ljava/lang/String;
    move-object v1, p0

    check-cast v1, Landroidx/lifecycle/ViewModel;

    invoke-static {v1}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v2

    new-instance v1, Lcom/example/localcast/viewmodel/LocalCastViewModel$checkTvStatus$1;

    const/4 v3, 0x0

    invoke-direct {v1, p0, v0, v3}, Lcom/example/localcast/viewmodel/LocalCastViewModel$checkTvStatus$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;Lkotlin/coroutines/Continuation;)V

    move-object v5, v1

    check-cast v5, Lkotlin/jvm/functions/Function2;

    const/4 v6, 0x3

    const/4 v7, 0x0

    const/4 v4, 0x0

    invoke-static/range {v2 .. v7}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 1188
    return-void
.end method

.method public final clearAllPlaybackHistory()V
    .locals 7

    .line 950
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {}, Lkotlin/collections/MapsKt;->emptyMap()Ljava/util/Map;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 951
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_continueWatchingList:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 952
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v1

    invoke-static {}, Lkotlinx/coroutines/Dispatchers;->getIO()Lkotlinx/coroutines/CoroutineDispatcher;

    move-result-object v0

    move-object v2, v0

    check-cast v2, Lkotlin/coroutines/CoroutineContext;

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$clearAllPlaybackHistory$1;

    const/4 v3, 0x0

    invoke-direct {v0, p0, v3}, Lcom/example/localcast/viewmodel/LocalCastViewModel$clearAllPlaybackHistory$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v4, v0

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x2

    const/4 v6, 0x0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 957
    return-void
.end method

.method public final clearDownloadNotice()V
    .locals 2

    .line 162
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_downloadNotice:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 163
    return-void
.end method

.method public final clearPairNotification()V
    .locals 2

    .line 723
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_pairNotificationMessage:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 724
    return-void
.end method

.method public final clearPlaybackPosition(Lcom/example/localcast/model/MediaItem;)V
    .locals 17
    .param p1, "item"    # Lcom/example/localcast/model/MediaItem;

    move-object/from16 v0, p0

    const-string v1, "item"

    move-object/from16 v2, p1

    invoke-static {v2, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 934
    invoke-static {v2}, Lcom/example/localcast/model/MediaModelsKt;->getVideoResumeKey(Lcom/example/localcast/model/MediaItem;)Ljava/lang/String;

    move-result-object v1

    .line 935
    .local v1, "key":Ljava/lang/String;
    iget-object v3, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v3, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v4, 0x0

    .line 1483
    .local v4, "$i$f$update\\1\\935":I
    :cond_0
    nop

    .line 1484
    invoke-interface {v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v5

    .line 1485
    .local v5, "prevValue\\1":Ljava/lang/Object;
    move-object v6, v5

    check-cast v6, Ljava/util/Map;

    .local v6, "current\\2":Ljava/util/Map;
    const/4 v7, 0x0

    .line 936
    .local v7, "$i$a$-update-LocalCastViewModel$clearPlaybackPosition$1\\2\\1485\\0":I
    invoke-static {v6, v1}, Lkotlin/collections/MapsKt;->minus(Ljava/util/Map;Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v8

    invoke-virtual {v2}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v9

    invoke-static {v8, v9}, Lkotlin/collections/MapsKt;->minus(Ljava/util/Map;Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v6

    .line 1485
    .end local v6    # "current\\2":Ljava/util/Map;
    .end local v7    # "$i$a$-update-LocalCastViewModel$clearPlaybackPosition$1\\2\\1485\\0":I
    nop

    .line 1486
    .local v6, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v3, v5, v6}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_0

    .line 1487
    nop

    .line 938
    .end local v3    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v4    # "$i$f$update\\1\\935":I
    .end local v5    # "prevValue\\1":Ljava/lang/Object;
    .end local v6    # "nextValue\\1":Ljava/lang/Object;
    iget-object v3, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_continueWatchingList:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/util/Map;

    invoke-interface {v4}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v4

    check-cast v4, Ljava/lang/Iterable;

    .line 939
    nop

    .local v4, "$this$filter\\3":Ljava/lang/Iterable;
    const/4 v5, 0x0

    .line 1488
    .local v5, "$i$f$filter\\3\\939":I
    new-instance v6, Ljava/util/ArrayList;

    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    check-cast v6, Ljava/util/Collection;

    .local v6, "destination\\4":Ljava/util/Collection;
    move-object v7, v4

    .local v7, "$this$filterTo\\4":Ljava/lang/Iterable;
    const/4 v8, 0x0

    .line 1489
    .local v8, "$i$f$filterTo\\4\\1488":I
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v9

    :cond_1
    :goto_0
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    move-result v10

    if-eqz v10, :cond_3

    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v10

    .local v10, "element\\4":Ljava/lang/Object;
    move-object v11, v10

    check-cast v11, Lcom/example/localcast/model/PlaybackProgress;

    .local v11, "it\\5":Lcom/example/localcast/model/PlaybackProgress;
    const/4 v12, 0x0

    .line 939
    .local v12, "$i$a$-filter-LocalCastViewModel$clearPlaybackPosition$2\\5\\1489\\0":I
    invoke-virtual {v11}, Lcom/example/localcast/model/PlaybackProgress;->getPositionMs()J

    move-result-wide v13

    const-wide/16 v15, 0x7d0

    cmp-long v13, v13, v15

    if-lez v13, :cond_2

    invoke-virtual {v11}, Lcom/example/localcast/model/PlaybackProgress;->isCompleted()Z

    move-result v13

    if-nez v13, :cond_2

    const/4 v13, 0x1

    goto :goto_1

    :cond_2
    const/4 v13, 0x0

    .line 1489
    .end local v11    # "it\\5":Lcom/example/localcast/model/PlaybackProgress;
    .end local v12    # "$i$a$-filter-LocalCastViewModel$clearPlaybackPosition$2\\5\\1489\\0":I
    :goto_1
    if-eqz v13, :cond_1

    invoke-interface {v6, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 1490
    .end local v10    # "element\\4":Ljava/lang/Object;
    :cond_3
    nop

    .end local v6    # "destination\\4":Ljava/util/Collection;
    .end local v7    # "$this$filterTo\\4":Ljava/lang/Iterable;
    .end local v8    # "$i$f$filterTo\\4\\1488":I
    check-cast v6, Ljava/util/List;

    .line 1488
    nop

    .end local v4    # "$this$filter\\3":Ljava/lang/Iterable;
    .end local v5    # "$i$f$filter\\3\\939":I
    check-cast v6, Ljava/lang/Iterable;

    .line 940
    nop

    .local v6, "$this$sortedByDescending\\6":Ljava/lang/Iterable;
    const/4 v4, 0x0

    .line 1491
    .local v4, "$i$f$sortedByDescending\\6\\940":I
    new-instance v5, Lcom/example/localcast/viewmodel/LocalCastViewModel$clearPlaybackPosition$$inlined$sortedByDescending$1;

    invoke-direct {v5}, Lcom/example/localcast/viewmodel/LocalCastViewModel$clearPlaybackPosition$$inlined$sortedByDescending$1;-><init>()V

    check-cast v5, Ljava/util/Comparator;

    invoke-static {v6, v5}, Lkotlin/collections/CollectionsKt;->sortedWith(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;

    move-result-object v4

    .line 938
    .end local v4    # "$i$f$sortedByDescending\\6\\940":I
    .end local v6    # "$this$sortedByDescending\\6":Ljava/lang/Iterable;
    invoke-interface {v3, v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 942
    move-object v3, v0

    check-cast v3, Landroidx/lifecycle/ViewModel;

    invoke-static {v3}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v4

    invoke-static {}, Lkotlinx/coroutines/Dispatchers;->getIO()Lkotlinx/coroutines/CoroutineDispatcher;

    move-result-object v3

    move-object v5, v3

    check-cast v5, Lkotlin/coroutines/CoroutineContext;

    new-instance v3, Lcom/example/localcast/viewmodel/LocalCastViewModel$clearPlaybackPosition$4;

    const/4 v6, 0x0

    invoke-direct {v3, v0, v1, v6}, Lcom/example/localcast/viewmodel/LocalCastViewModel$clearPlaybackPosition$4;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;Lkotlin/coroutines/Continuation;)V

    move-object v7, v3

    check-cast v7, Lkotlin/jvm/functions/Function2;

    const/4 v8, 0x2

    const/4 v9, 0x0

    invoke-static/range {v4 .. v9}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 947
    return-void
.end method

.method public final clearResumeProgress(Lcom/example/localcast/model/PlaybackProgress;)V
    .locals 17
    .param p1, "record"    # Lcom/example/localcast/model/PlaybackProgress;

    move-object/from16 v0, p0

    if-nez p1, :cond_0

    return-void

    :cond_0
    invoke-virtual/range {p1 .. p1}, Lcom/example/localcast/model/PlaybackProgress;->getVideoKey()Ljava/lang/String;

    move-result-object v1

    invoke-virtual/range {p1 .. p1}, Lcom/example/localcast/model/PlaybackProgress;->getVideoId()Ljava/lang/String;

    move-result-object v2

    iget-object v3, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    :goto_0
    invoke-interface {v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v5

    move-object v6, v5

    check-cast v6, Ljava/util/Map;

    invoke-static {v6, v1}, Lkotlin/collections/MapsKt;->minus(Ljava/util/Map;Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v6

    invoke-static {v6, v2}, Lkotlin/collections/MapsKt;->minus(Ljava/util/Map;Ljava/lang/Object;)Ljava/util/Map;

    move-result-object v6

    invoke-interface {v3, v5, v6}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v7

    if-nez v7, :cond_1

    goto :goto_0

    :cond_1
    iget-object v3, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_continueWatchingList:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Iterable;

    new-instance v6, Ljava/util/ArrayList;

    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :cond_2
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_3

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    move-object v9, v8

    check-cast v9, Lcom/example/localcast/model/PlaybackProgress;

    invoke-virtual {v9}, Lcom/example/localcast/model/PlaybackProgress;->getVideoKey()Ljava/lang/String;

    move-result-object v10

    invoke-static {v10, v1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v10

    if-nez v10, :cond_2

    invoke-virtual {v9}, Lcom/example/localcast/model/PlaybackProgress;->getVideoId()Ljava/lang/String;

    move-result-object v10

    invoke-static {v10, v2}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v10

    if-nez v10, :cond_2

    invoke-virtual {v6, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    goto :goto_1

    :cond_3
    invoke-interface {v3, v6}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    move-object v3, v0

    check-cast v3, Landroidx/lifecycle/ViewModel;

    invoke-static {v3}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v4

    invoke-static {}, Lkotlinx/coroutines/Dispatchers;->getIO()Lkotlinx/coroutines/CoroutineDispatcher;

    move-result-object v5

    new-instance v7, Lcom/example/localcast/viewmodel/LocalCastViewModel$clearPlaybackPosition$4;

    const/4 v8, 0x0

    invoke-direct {v7, v0, v1, v8}, Lcom/example/localcast/viewmodel/LocalCastViewModel$clearPlaybackPosition$4;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;Lkotlin/coroutines/Continuation;)V

    const/4 v8, 0x2

    const/4 v9, 0x0

    invoke-static/range {v4 .. v9}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    return-void
.end method

.method public final connectTvDirectly(Ljava/lang/String;ILjava/lang/String;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;)V
    .locals 16
    .param p1, "host"    # Ljava/lang/String;
    .param p2, "port"    # I
    .param p3, "pin"    # Ljava/lang/String;
    .param p4, "onSuccess"    # Lkotlin/jvm/functions/Function0;
    .param p5, "onError"    # Lkotlin/jvm/functions/Function1;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            "I",
            "Ljava/lang/String;",
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;",
            "Lkotlin/jvm/functions/Function1<",
            "-",
            "Ljava/lang/String;",
            "Lkotlin/Unit;",
            ">;)V"
        }
    .end annotation

    move-object/from16 v1, p0

    move-object/from16 v8, p1

    move-object/from16 v9, p3

    move-object/from16 v6, p5

    const-string v0, "host"

    invoke-static {v8, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "pin"

    invoke-static {v9, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onSuccess"

    move-object/from16 v5, p4

    invoke-static {v5, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onError"

    invoke-static {v6, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 826
    move-object v0, v8

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->trim(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v2

    .line 827
    .local v2, "cleanHost":Ljava/lang/String;
    move-object v0, v9

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->trim(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v4

    .line 828
    .local v4, "cleanPin":Ljava/lang/String;
    move-object v0, v2

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_0

    .line 829
    const-string v0, "Phone IP address cannot be empty. Please enter your phone IP."

    .line 830
    .local v0, "err":Ljava/lang/String;
    iget-object v3, v1, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPairingError:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v3, v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 831
    invoke-interface {v6, v0}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;

    .line 832
    return-void

    .line 834
    .end local v0    # "err":Ljava/lang/String;
    :cond_0
    move-object v0, v4

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_1

    .line 835
    const-string v0, "Please enter the pairing PIN shown on your phone screen."

    .line 836
    .restart local v0    # "err":Ljava/lang/String;
    iget-object v3, v1, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPairingError:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v3, v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 837
    invoke-interface {v6, v0}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;

    .line 838
    return-void

    .line 841
    .end local v0    # "err":Ljava/lang/String;
    :cond_1
    iget-object v0, v1, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvHost:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 842
    iget-object v0, v1, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPort:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static/range {p2 .. p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    invoke-interface {v0, v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 843
    iget-object v0, v1, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPairingError:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v3, 0x0

    invoke-interface {v0, v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 844
    iget-object v0, v1, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isConnectingTv:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v3, 0x1

    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v3

    invoke-interface {v0, v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 846
    move-object v0, v1

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v10

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$connectTvDirectly$3;

    const/4 v7, 0x0

    move/from16 v3, p2

    invoke-direct/range {v0 .. v7}, Lcom/example/localcast/viewmodel/LocalCastViewModel$connectTvDirectly$3;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;ILjava/lang/String;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;Lkotlin/coroutines/Continuation;)V

    move-object v13, v0

    check-cast v13, Lkotlin/jvm/functions/Function2;

    const/4 v14, 0x3

    const/4 v15, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    invoke-static/range {v10 .. v15}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 875
    return-void
.end method

.method public final cycleTvVideoResizeMode()V
    .locals 2

    .line 244
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvVideoResizeMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvVideoResizeMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    move-result v1

    add-int/lit8 v1, v1, 0x1

    rem-int/lit8 v1, v1, 0x3

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 245
    return-void
.end method

.method public final declinePairRequest(Lcom/example/localcast/model/IncomingPairRequest;)V
    .locals 2
    .param p1, "request"    # Lcom/example/localcast/model/IncomingPairRequest;

    const-string v0, "request"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 718
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {p1}, Lcom/example/localcast/model/IncomingPairRequest;->getRequestId()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Lcom/example/localcast/network/LocalNanoHttpServer;->declinePairRequest(Ljava/lang/String;)V

    .line 719
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_incomingPairRequest:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 720
    return-void
.end method

.method public final deleteTvDownloaded(Ljava/lang/String;)V
    .locals 1
    .param p1, "id"    # Ljava/lang/String;

    const-string v0, "id"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1077
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v0, p1}, Lcom/example/localcast/storage/MediaRepository;->deleteTvDownloadedFile(Ljava/lang/String;)V

    .line 1078
    return-void
.end method

.method public final disconnectTv()V
    .locals 2

    .line 882
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 883
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvSessionToken:Lkotlinx/coroutines/flow/MutableStateFlow;

    const-string v1, ""

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 884
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnectedDeviceName:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 885
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvHost:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 886
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvMediaList:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 887
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activeTvVideo:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 888
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPairingError:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 889
    return-void
.end method

.method public final dismissDeviceSetupScreen()V
    .locals 2

    .line 512
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 513
    return-void
.end method

.method public final downloadTvFile(Lcom/example/localcast/model/MediaItem;Ljava/lang/String;)V
    .locals 7
    .param p1, "item"    # Lcom/example/localcast/model/MediaItem;
    .param p2, "directStreamUri"    # Ljava/lang/String;

    const-string v0, "item"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1032
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v1

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$downloadTvFile$1;

    const/4 v2, 0x0

    invoke-direct {v0, p1, p0, p2, v2}, Lcom/example/localcast/viewmodel/LocalCastViewModel$downloadTvFile$1;-><init>(Lcom/example/localcast/model/MediaItem;Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;Lkotlin/coroutines/Continuation;)V

    move-object v4, v0

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v3, 0x0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 1074
    return-void
.end method

.method public final fetchTvMedia()V
    .locals 12

    .line 1012
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvHost:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    move-object v3, v0

    check-cast v3, Ljava/lang/String;

    .line 1013
    .local v3, "host":Ljava/lang/String;
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvPort:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Number;

    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    move-result v4

    .line 1014
    .local v4, "port":I
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvSessionToken:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    move-object v5, v0

    check-cast v5, Ljava/lang/String;

    .line 1015
    .local v5, "token":Ljava/lang/String;
    move-object v0, v3

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_1

    move-object v0, v5

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v0

    if-eqz v0, :cond_0

    goto :goto_0

    .line 1017
    :cond_0
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v0

    new-instance v1, Lcom/example/localcast/viewmodel/LocalCastViewModel$fetchTvMedia$1;

    const/4 v6, 0x0

    move-object v2, p0

    invoke-direct/range {v1 .. v6}, Lcom/example/localcast/viewmodel/LocalCastViewModel$fetchTvMedia$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;ILjava/lang/String;Lkotlin/coroutines/Continuation;)V

    move-object v9, v1

    check-cast v9, Lkotlin/jvm/functions/Function2;

    const/4 v10, 0x3

    const/4 v11, 0x0

    const/4 v7, 0x0

    const/4 v8, 0x0

    move-object v6, v0

    invoke-static/range {v6 .. v11}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 1029
    return-void

    .line 1015
    :cond_1
    :goto_0
    return-void
.end method

.method public final getActivePhotoIndex()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation

    .line 153
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->activePhotoIndex:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getActiveTvVideo()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;"
        }
    .end annotation

    .line 150
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->activeTvVideo:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getAppMode()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/AppMode;",
            ">;"
        }
    .end annotation

    .line 104
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->appMode:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getAuthorizedFolders()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaFolder;",
            ">;>;"
        }
    .end annotation

    .line 126
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->authorizedFolders:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getBrowserUrl()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 249
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->browserUrl:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getContinueWatchingList()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/PlaybackProgress;",
            ">;>;"
        }
    .end annotation

    .line 136
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->continueWatchingList:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getCurrentTrack()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;"
        }
    .end annotation

    .line 140
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->currentTrack:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getDiagnostics()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/NetworkDiagnosticsInfo;",
            ">;"
        }
    .end annotation

    .line 428
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->diagnostics:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getDiscoveredPhones()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/network/DiscoveredServer;",
            ">;>;"
        }
    .end annotation

    .line 194
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->discoveredPhones:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getDownloadNotice()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 159
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->downloadNotice:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getGamepadCustomization()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/viewmodel/GamepadCustomization;",
            ">;"
        }
    .end annotation

    .line 1335
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->gamepadCustomization:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getIncomingPairRequest()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/IncomingPairRequest;",
            ">;"
        }
    .end annotation

    .line 201
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->incomingPairRequest:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getLastTvRemoteCommandReceived()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/remote/TvRemoteCommand;",
            ">;"
        }
    .end annotation

    .line 1120
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->lastTvRemoteCommandReceived:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getMediaItems()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
        }
    .end annotation

    .line 127
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->mediaItems:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getMobileScreen()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/viewmodel/MobileScreen;",
            ">;"
        }
    .end annotation

    .line 108
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->mobileScreen:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getMusicProgressSec()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Float;",
            ">;"
        }
    .end annotation

    .line 146
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->musicProgressSec:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getPairNotificationMessage()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 213
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->pairNotificationMessage:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getPairingPhoneTarget()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/network/DiscoveredServer;",
            ">;"
        }
    .end annotation

    .line 210
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->pairingPhoneTarget:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getPlaybackHistory()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Lcom/example/localcast/model/PlaybackProgress;",
            ">;>;"
        }
    .end annotation

    .line 133
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->playbackHistory:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getRemoteKeyEventFlow()Lkotlinx/coroutines/flow/SharedFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/SharedFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation

    .line 1133
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->remoteKeyEventFlow:Lkotlinx/coroutines/flow/SharedFlow;

    return-object v0
.end method

.method public final getRemoteLatency()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Long;",
            ">;"
        }
    .end annotation

    .line 1114
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->remoteLatency:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getSavedPlayback(Lcom/example/localcast/model/MediaItem;)Lcom/example/localcast/model/PlaybackProgress;
    .locals 13
    .param p1, "item"    # Lcom/example/localcast/model/MediaItem;

    .line 892
    const/4 v0, 0x0

    if-nez p1, :cond_0

    return-object v0

    .line 893
    :cond_0
    invoke-static {p1}, Lcom/example/localcast/model/MediaModelsKt;->getVideoResumeKey(Lcom/example/localcast/model/MediaItem;)Ljava/lang/String;

    move-result-object v1

    .line 894
    .local v1, "key":Ljava/lang/String;
    iget-object v2, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/util/Map;

    .line 895
    .local v2, "map":Ljava/util/Map;
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lcom/example/localcast/model/PlaybackProgress;

    if-nez v3, :cond_5

    .line 896
    invoke-virtual {p1}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v3

    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lcom/example/localcast/model/PlaybackProgress;

    .line 895
    if-nez v3, :cond_5

    .line 897
    invoke-interface {v2}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v3

    check-cast v3, Ljava/lang/Iterable;

    .local v3, "$this$firstOrNull\\1":Ljava/lang/Iterable;
    const/4 v4, 0x0

    .line 1472
    .local v4, "$i$f$firstOrNull\\1\\897":I
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :cond_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_4

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    .local v6, "element\\1":Ljava/lang/Object;
    move-object v7, v6

    check-cast v7, Lcom/example/localcast/model/PlaybackProgress;

    .local v7, "it\\2":Lcom/example/localcast/model/PlaybackProgress;
    const/4 v8, 0x0

    .line 897
    .local v8, "$i$a$-firstOrNull-LocalCastViewModel$getSavedPlayback$1\\2\\1472\\0":I
    invoke-virtual {v7}, Lcom/example/localcast/model/PlaybackProgress;->getVideoName()Ljava/lang/String;

    move-result-object v9

    invoke-virtual {p1}, Lcom/example/localcast/model/MediaItem;->getName()Ljava/lang/String;

    move-result-object v10

    invoke-static {v9, v10}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_3

    invoke-virtual {p1}, Lcom/example/localcast/model/MediaItem;->getSizeBytes()J

    move-result-wide v9

    const-wide/16 v11, 0x0

    cmp-long v9, v9, v11

    if-lez v9, :cond_2

    invoke-virtual {v7}, Lcom/example/localcast/model/PlaybackProgress;->getSizeBytes()J

    move-result-wide v9

    invoke-virtual {p1}, Lcom/example/localcast/model/MediaItem;->getSizeBytes()J

    move-result-wide v11

    cmp-long v9, v9, v11

    if-nez v9, :cond_3

    :cond_2
    const/4 v9, 0x1

    goto :goto_0

    :cond_3
    const/4 v9, 0x0

    .line 1472
    .end local v7    # "it\\2":Lcom/example/localcast/model/PlaybackProgress;
    .end local v8    # "$i$a$-firstOrNull-LocalCastViewModel$getSavedPlayback$1\\2\\1472\\0":I
    :goto_0
    if-eqz v9, :cond_1

    move-object v0, v6

    goto :goto_1

    .line 1473
    .end local v6    # "element\\1":Ljava/lang/Object;
    :cond_4
    nop

    .end local v3    # "$this$firstOrNull\\1":Ljava/lang/Iterable;
    .end local v4    # "$i$f$firstOrNull\\1\\897":I
    :goto_1
    move-object v3, v0

    check-cast v3, Lcom/example/localcast/model/PlaybackProgress;

    .line 895
    :cond_5
    return-object v3
.end method

.method public final getServerInfo()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/ServerInfo;",
            ">;"
        }
    .end annotation

    .line 123
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->serverInfo:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTargetTvIp()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 1111
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->targetTvIp:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTransfers()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/TransferItem;",
            ">;>;"
        }
    .end annotation

    .line 128
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->transfers:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvAudioBoost()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 220
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvAudioBoost:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvBufferAheadMode()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 229
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvBufferAheadMode:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvConnected()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 168
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvConnected:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvConnectedDeviceName()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 171
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvConnectedDeviceName:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvDownloads()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
        }
    .end annotation

    .line 129
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvDownloads:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvHost()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 174
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvHost:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvKeepScreenOn()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 223
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvKeepScreenOn:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvMediaList()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
        }
    .end annotation

    .line 190
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvMediaList:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvOverscanPadding()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 217
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvOverscanPadding:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvPairingError()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 186
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvPairingError:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvPort()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation

    .line 177
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvPort:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvRemoteClient()Lcom/example/localcast/remote/TvRemoteClient;
    .locals 1

    .line 1108
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvRemoteClient:Lcom/example/localcast/remote/TvRemoteClient;

    return-object v0
.end method

.method public final getTvScreen()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/viewmodel/TvScreen;",
            ">;"
        }
    .end annotation

    .line 111
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvScreen:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvSessionToken()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 180
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvSessionToken:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvStatusInfo()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/remote/TvStatusInfo;",
            ">;"
        }
    .end annotation

    .line 1117
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvStatusInfo:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getTvVideoResizeMode()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Integer;",
            ">;"
        }
    .end annotation

    .line 226
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->tvVideoResizeMode:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getVpnServerLocation()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation

    .line 255
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->vpnServerLocation:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getVpnState()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/VpnState;",
            ">;"
        }
    .end annotation

    .line 261
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->vpnState:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getWifiState()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Lcom/example/localcast/model/WifiState;",
            ">;"
        }
    .end annotation

    .line 264
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->wifiState:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isConnectingTv()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 183
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isConnectingTv:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isDesktopMode()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 258
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isDesktopMode:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isDeviceSetupScreenVisible()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 486
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isDiscoveringPhones()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 197
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isDiscoveringPhones:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isPairingApprovedAndConnected()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 207
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isPairingApprovedAndConnected:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isPairingWaitingApproval()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 204
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isPairingWaitingApproval:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isPhotoSlideshowActive()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 156
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isPhotoSlideshowActive:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isPlayingMusic()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 143
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isPlayingMusic:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isRoleAlreadySaved()Z
    .locals 3

    .line 488
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    const-string v1, "localcast_role_configured"

    const/4 v2, 0x0

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v0

    return v0
.end method

.method public final isTvAccessibilityEnabled()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 1127
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isTvAccessibilityEnabled:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isTvBackgroundServiceRunning()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 1130
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isTvBatteryOptIgnored()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 1124
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isTvBatteryOptIgnored:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final isVpnShieldEnabled()Lkotlinx/coroutines/flow/StateFlow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/StateFlow<",
            "Ljava/lang/Boolean;",
            ">;"
        }
    .end annotation

    .line 252
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->isVpnShieldEnabled:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final navigateMobile(Lcom/example/localcast/viewmodel/MobileScreen;)V
    .locals 1
    .param p1, "screen"    # Lcom/example/localcast/viewmodel/MobileScreen;

    const-string v0, "screen"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 520
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_mobileScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 521
    return-void
.end method

.method public final navigateTv(Lcom/example/localcast/viewmodel/TvScreen;)V
    .locals 1
    .param p1, "screen"    # Lcom/example/localcast/viewmodel/TvScreen;

    const-string v0, "screen"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 524
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 525
    return-void
.end method

.method public final navigateTvBackFromPlayer()V
    .locals 2

    .line 1007
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->previousTvScreen:Lcom/example/localcast/viewmodel/TvScreen;

    sget-object v1, Lcom/example/localcast/viewmodel/TvScreen;->PLAYER:Lcom/example/localcast/viewmodel/TvScreen;

    if-eq v0, v1, :cond_0

    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->previousTvScreen:Lcom/example/localcast/viewmodel/TvScreen;

    goto :goto_0

    :cond_0
    sget-object v0, Lcom/example/localcast/viewmodel/TvScreen;->VIDEOS:Lcom/example/localcast/viewmodel/TvScreen;

    .line 1008
    .local v0, "target":Lcom/example/localcast/viewmodel/TvScreen;
    :goto_0
    invoke-virtual {p0, v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->navigateTv(Lcom/example/localcast/viewmodel/TvScreen;)V

    .line 1009
    return-void
.end method

.method public final nextPhoto(I)V
    .locals 2
    .param p1, "total"    # I

    .line 682
    if-lez p1, :cond_0

    .line 683
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    move-result v1

    add-int/lit8 v1, v1, 0x1

    rem-int/2addr v1, p1

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 685
    :cond_0
    return-void
.end method

.method public final nextTrack()V
    .locals 13

    .line 631
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_appMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    sget-object v1, Lcom/example/localcast/model/AppMode;->TV_RECEIVER:Lcom/example/localcast/model/AppMode;

    const/4 v2, 0x0

    const/4 v3, 0x1

    if-ne v0, v1, :cond_3

    .line 632
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvMediaList:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Iterable;

    .local v0, "$this$filter\\1":Ljava/lang/Iterable;
    const/4 v1, 0x0

    .line 1446
    .local v1, "$i$f$filter\\1\\632":I
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    check-cast v4, Ljava/util/Collection;

    .local v4, "destination\\2":Ljava/util/Collection;
    move-object v5, v0

    .local v5, "$this$filterTo\\2":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 1447
    .local v6, "$i$f$filterTo\\2\\1446":I
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :cond_0
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_2

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    .local v8, "element\\2":Ljava/lang/Object;
    move-object v9, v8

    check-cast v9, Lcom/example/localcast/model/MediaItem;

    .local v9, "it\\3":Lcom/example/localcast/model/MediaItem;
    const/4 v10, 0x0

    .line 632
    .local v10, "$i$a$-filter-LocalCastViewModel$nextTrack$list$1\\3\\1447\\0":I
    invoke-virtual {v9}, Lcom/example/localcast/model/MediaItem;->getType()Lcom/example/localcast/model/MediaType;

    move-result-object v11

    sget-object v12, Lcom/example/localcast/model/MediaType;->AUDIO:Lcom/example/localcast/model/MediaType;

    if-ne v11, v12, :cond_1

    move v9, v3

    goto :goto_1

    :cond_1
    move v9, v2

    .line 1447
    .end local v9    # "it\\3":Lcom/example/localcast/model/MediaItem;
    .end local v10    # "$i$a$-filter-LocalCastViewModel$nextTrack$list$1\\3\\1447\\0":I
    :goto_1
    if-eqz v9, :cond_0

    invoke-interface {v4, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 1448
    .end local v8    # "element\\2":Ljava/lang/Object;
    :cond_2
    nop

    .end local v4    # "destination\\2":Ljava/util/Collection;
    .end local v5    # "$this$filterTo\\2":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filterTo\\2\\1446":I
    move-object v2, v4

    check-cast v2, Ljava/util/List;

    .line 1446
    nop

    .end local v0    # "$this$filter\\1":Ljava/lang/Iterable;
    .end local v1    # "$i$f$filter\\1\\632":I
    goto :goto_4

    .line 634
    :cond_3
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v0}, Lcom/example/localcast/storage/MediaRepository;->getMediaItems()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v0

    invoke-interface {v0}, Lkotlinx/coroutines/flow/StateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Iterable;

    .local v0, "$this$filter\\4":Ljava/lang/Iterable;
    const/4 v1, 0x0

    .line 1449
    .local v1, "$i$f$filter\\4\\634":I
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    check-cast v4, Ljava/util/Collection;

    .local v4, "destination\\5":Ljava/util/Collection;
    move-object v5, v0

    .local v5, "$this$filterTo\\5":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 1450
    .local v6, "$i$f$filterTo\\5\\1449":I
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :cond_4
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_6

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    .local v8, "element\\5":Ljava/lang/Object;
    move-object v9, v8

    check-cast v9, Lcom/example/localcast/model/MediaItem;

    .local v9, "it\\6":Lcom/example/localcast/model/MediaItem;
    const/4 v10, 0x0

    .line 634
    .local v10, "$i$a$-filter-LocalCastViewModel$nextTrack$list$2\\6\\1450\\0":I
    invoke-virtual {v9}, Lcom/example/localcast/model/MediaItem;->getType()Lcom/example/localcast/model/MediaType;

    move-result-object v11

    sget-object v12, Lcom/example/localcast/model/MediaType;->AUDIO:Lcom/example/localcast/model/MediaType;

    if-ne v11, v12, :cond_5

    move v9, v3

    goto :goto_3

    :cond_5
    move v9, v2

    .line 1450
    .end local v9    # "it\\6":Lcom/example/localcast/model/MediaItem;
    .end local v10    # "$i$a$-filter-LocalCastViewModel$nextTrack$list$2\\6\\1450\\0":I
    :goto_3
    if-eqz v9, :cond_4

    invoke-interface {v4, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_2

    .line 1451
    .end local v8    # "element\\5":Ljava/lang/Object;
    :cond_6
    nop

    .end local v4    # "destination\\5":Ljava/util/Collection;
    .end local v5    # "$this$filterTo\\5":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filterTo\\5\\1449":I
    move-object v2, v4

    check-cast v2, Ljava/util/List;

    .line 1449
    nop

    .line 631
    .end local v0    # "$this$filter\\4":Ljava/lang/Iterable;
    .end local v1    # "$i$f$filter\\4\\634":I
    :goto_4
    nop

    .line 636
    .local v2, "list":Ljava/util/List;
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_7

    return-void

    .line 637
    :cond_7
    move-object v0, v2

    .local v0, "$this$indexOfFirst\\7":Ljava/util/List;
    const/4 v1, 0x0

    .line 1452
    .local v1, "$i$f$indexOfFirst\\7\\637":I
    const/4 v3, 0x0

    .line 1453
    .local v3, "index\\7":I
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :goto_5
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v5

    if-eqz v5, :cond_a

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    .line 1454
    .local v5, "item\\7":Ljava/lang/Object;
    move-object v6, v5

    check-cast v6, Lcom/example/localcast/model/MediaItem;

    .local v6, "it\\8":Lcom/example/localcast/model/MediaItem;
    const/4 v7, 0x0

    .line 637
    .local v7, "$i$a$-indexOfFirst-LocalCastViewModel$nextTrack$currentIdx$1\\8\\1454\\0":I
    invoke-virtual {v6}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v8

    iget-object v9, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_currentTrack:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v9}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v9

    check-cast v9, Lcom/example/localcast/model/MediaItem;

    if-eqz v9, :cond_8

    invoke-virtual {v9}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v9

    goto :goto_6

    :cond_8
    const/4 v9, 0x0

    :goto_6
    invoke-static {v8, v9}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v6

    .line 1454
    .end local v6    # "it\\8":Lcom/example/localcast/model/MediaItem;
    .end local v7    # "$i$a$-indexOfFirst-LocalCastViewModel$nextTrack$currentIdx$1\\8\\1454\\0":I
    if-eqz v6, :cond_9

    .line 1455
    goto :goto_7

    .line 1456
    :cond_9
    nop

    .end local v5    # "item\\7":Ljava/lang/Object;
    add-int/lit8 v3, v3, 0x1

    goto :goto_5

    .line 1458
    :cond_a
    const/4 v4, -0x1

    move v3, v4

    .line 637
    .end local v0    # "$this$indexOfFirst\\7":Ljava/util/List;
    .end local v1    # "$i$f$indexOfFirst\\7\\637":I
    .end local v3    # "index\\7":I
    :goto_7
    nop

    .line 638
    .local v3, "currentIdx":I
    add-int/lit8 v0, v3, 0x1

    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v1

    rem-int/2addr v0, v1

    .line 639
    .local v0, "nextIdx":I
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    const-string v4, "get(...)"

    invoke-static {v1, v4}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v1, Lcom/example/localcast/model/MediaItem;

    invoke-virtual {p0, v1}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->playTrack(Lcom/example/localcast/model/MediaItem;)V

    .line 640
    return-void
.end method

.method protected onCleared()V
    .locals 3

    .line 1353
    invoke-super {p0}, Landroidx/lifecycle/AndroidViewModel;->onCleared()V

    .line 1354
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {v0}, Lcom/example/localcast/network/LocalNanoHttpServer;->stopSafe()V

    .line 1355
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->slideshowJob:Lkotlinx/coroutines/Job;

    const/4 v1, 0x1

    const/4 v2, 0x0

    if-eqz v0, :cond_0

    invoke-static {v0, v2, v1, v2}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 1356
    :cond_0
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->musicJob:Lkotlinx/coroutines/Job;

    if-eqz v0, :cond_1

    invoke-static {v0, v2, v1, v2}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 1357
    :cond_1
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->vpnJob:Lkotlinx/coroutines/Job;

    if-eqz v0, :cond_2

    invoke-static {v0, v2, v1, v2}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 1358
    :cond_2
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->speedTestJob:Lkotlinx/coroutines/Job;

    if-eqz v0, :cond_3

    invoke-static {v0, v2, v1, v2}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 1359
    :cond_3
    return-void
.end method

.method public final onTvRemoteCommand(Lcom/example/localcast/remote/TvRemoteCommand;)V
    .locals 7
    .param p1, "cmd"    # Lcom/example/localcast/remote/TvRemoteCommand;

    const-string v0, "cmd"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1191
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_lastTvRemoteCommandReceived:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 1192
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v1

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$onTvRemoteCommand$1;

    const/4 v2, 0x0

    invoke-direct {v0, p1, p0, v2}, Lcom/example/localcast/viewmodel/LocalCastViewModel$onTvRemoteCommand$1;-><init>(Lcom/example/localcast/remote/TvRemoteCommand;Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v4, v0

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v3, 0x0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 1300
    return-void
.end method

.method public final openTvAccessibilitySettings(Landroid/content/Context;)V
    .locals 1
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1313
    sget-object v0, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->INSTANCE:Lcom/example/localcast/remote/TvBackgroundPermissionManager;

    invoke-virtual {v0, p1}, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->openAccessibilitySettings(Landroid/content/Context;)V

    .line 1314
    return-void
.end method

.method public final optimizeWifiDns()V
    .locals 23

    .line 391
    move-object/from16 v0, p0

    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_wifiState:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v2, 0x0

    .line 1411
    .local v2, "$i$f$update\\1\\391":I
    :cond_0
    nop

    .line 1412
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    .line 1413
    .local v3, "prevValue\\1":Ljava/lang/Object;
    move-object v4, v3

    check-cast v4, Lcom/example/localcast/model/WifiState;

    .local v4, "it\\2":Lcom/example/localcast/model/WifiState;
    const/16 v22, 0x0

    .line 392
    .local v22, "$i$a$-update-LocalCastViewModel$optimizeWifiDns$1\\2\\1413\\0":I
    nop

    .line 393
    nop

    .line 394
    nop

    .line 392
    const/16 v20, 0x7cff

    const/16 v21, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const/4 v8, 0x0

    const/4 v9, 0x0

    const/4 v10, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const-string v13, "1.1.1.1 (Cloudflare Ultra Fast \u2022 9ms)"

    const/4 v14, 0x1

    const/4 v15, 0x0

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    invoke-static/range {v4 .. v21}, Lcom/example/localcast/model/WifiState;->copy$default(Lcom/example/localcast/model/WifiState;Ljava/lang/String;Ljava/lang/String;IILjava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZFFIIILjava/lang/Object;)Lcom/example/localcast/model/WifiState;

    move-result-object v5

    .line 395
    nop

    .line 1413
    .end local v4    # "it\\2":Lcom/example/localcast/model/WifiState;
    .end local v22    # "$i$a$-update-LocalCastViewModel$optimizeWifiDns$1\\2\\1413\\0":I
    nop

    .line 1414
    .local v5, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v3, v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_0

    .line 1415
    nop

    .line 397
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v2    # "$i$f$update\\1\\391":I
    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .end local v5    # "nextValue\\1":Ljava/lang/Object;
    return-void
.end method

.method public final pingConnectedTv()V
    .locals 8

    .line 1169
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_targetTvIp:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_0

    .line 1380
    const/4 v0, 0x0

    .line 1169
    .local v0, "$i$a$-ifBlank-LocalCastViewModel$pingConnectedTv$target$1\\1\\1169\\0":I
    nop

    .end local v0    # "$i$a$-ifBlank-LocalCastViewModel$pingConnectedTv$target$1\\1\\1169\\0":I
    const-string v0, "127.0.0.1"

    :cond_0
    check-cast v0, Ljava/lang/String;

    .line 1170
    .local v0, "target":Ljava/lang/String;
    move-object v1, p0

    check-cast v1, Landroidx/lifecycle/ViewModel;

    invoke-static {v1}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v2

    new-instance v1, Lcom/example/localcast/viewmodel/LocalCastViewModel$pingConnectedTv$1;

    const/4 v3, 0x0

    invoke-direct {v1, p0, v0, v3}, Lcom/example/localcast/viewmodel/LocalCastViewModel$pingConnectedTv$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;Lkotlin/coroutines/Continuation;)V

    move-object v5, v1

    check-cast v5, Lkotlin/jvm/functions/Function2;

    const/4 v6, 0x3

    const/4 v7, 0x0

    const/4 v4, 0x0

    invoke-static/range {v2 .. v7}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 1178
    return-void
.end method

.method public final playContinueWatching(Lcom/example/localcast/model/PlaybackProgress;Lkotlin/jvm/functions/Function0;)V
    .locals 31
    .param p1, "record"    # Lcom/example/localcast/model/PlaybackProgress;
    .param p2, "onNeedConnection"    # Lkotlin/jvm/functions/Function0;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lcom/example/localcast/model/PlaybackProgress;",
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;)V"
        }
    .end annotation

    move-object/from16 v0, p0

    const-string v1, "record"

    move-object/from16 v2, p1

    invoke-static {v2, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v1, "onNeedConnection"

    move-object/from16 v3, p2

    invoke-static {v3, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 961
    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvMediaList:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Iterable;

    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :cond_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v4

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x1

    if-eqz v4, :cond_3

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v4

    move-object v8, v4

    check-cast v8, Lcom/example/localcast/model/MediaItem;

    .local v8, "it\\2":Lcom/example/localcast/model/MediaItem;
    const/4 v9, 0x0

    .line 962
    .local v9, "$i$a$-find-LocalCastViewModel$playContinueWatching$inTvMedia$1\\2\\961\\0":I
    invoke-virtual {v8}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getVideoId()Ljava/lang/String;

    move-result-object v11

    invoke-static {v10, v11}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v10

    if-nez v10, :cond_2

    invoke-virtual {v8}, Lcom/example/localcast/model/MediaItem;->getName()Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getVideoName()Ljava/lang/String;

    move-result-object v11

    invoke-static {v10, v11}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_1

    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getSizeBytes()J

    move-result-wide v10

    const-wide/16 v12, 0x0

    cmp-long v10, v10, v12

    if-lez v10, :cond_2

    invoke-virtual {v8}, Lcom/example/localcast/model/MediaItem;->getSizeBytes()J

    move-result-wide v10

    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getSizeBytes()J

    move-result-wide v12

    cmp-long v10, v10, v12

    if-nez v10, :cond_1

    goto :goto_0

    :cond_1
    move v8, v6

    goto :goto_1

    :cond_2
    :goto_0
    move v8, v7

    .line 961
    .end local v8    # "it\\2":Lcom/example/localcast/model/MediaItem;
    .end local v9    # "$i$a$-find-LocalCastViewModel$playContinueWatching$inTvMedia$1\\2\\961\\0":I
    :goto_1
    if-eqz v8, :cond_0

    goto :goto_2

    :cond_3
    move-object v4, v5

    :goto_2
    move-object v1, v4

    check-cast v1, Lcom/example/localcast/model/MediaItem;

    .line 964
    .local v1, "inTvMedia":Lcom/example/localcast/model/MediaItem;
    if-eqz v1, :cond_4

    .line 965
    invoke-virtual {v0, v1}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->playTvVideo(Lcom/example/localcast/model/MediaItem;)V

    .line 966
    return-void

    .line 970
    :cond_4
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v4}, Lcom/example/localcast/storage/MediaRepository;->getTvDownloads()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v4

    invoke-interface {v4}, Lkotlinx/coroutines/flow/StateFlow;->getValue()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Iterable;

    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :cond_5
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_8

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    move-object v9, v8

    check-cast v9, Lcom/example/localcast/model/MediaItem;

    .local v9, "it\\4":Lcom/example/localcast/model/MediaItem;
    const/4 v10, 0x0

    .line 971
    .local v10, "$i$a$-find-LocalCastViewModel$playContinueWatching$inDownloads$1\\4\\970\\0":I
    invoke-virtual {v9}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v11

    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getVideoId()Ljava/lang/String;

    move-result-object v12

    invoke-static {v11, v12}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v11

    if-nez v11, :cond_7

    invoke-virtual {v9}, Lcom/example/localcast/model/MediaItem;->getName()Ljava/lang/String;

    move-result-object v11

    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getVideoName()Ljava/lang/String;

    move-result-object v12

    invoke-static {v11, v12}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_6

    goto :goto_3

    :cond_6
    move v9, v6

    goto :goto_4

    :cond_7
    :goto_3
    move v9, v7

    .line 970
    .end local v9    # "it\\4":Lcom/example/localcast/model/MediaItem;
    .end local v10    # "$i$a$-find-LocalCastViewModel$playContinueWatching$inDownloads$1\\4\\970\\0":I
    :goto_4
    if-eqz v9, :cond_5

    move-object v5, v8

    :cond_8
    move-object v4, v5

    check-cast v4, Lcom/example/localcast/model/MediaItem;

    .line 973
    .local v4, "inDownloads":Lcom/example/localcast/model/MediaItem;
    if-eqz v4, :cond_9

    .line 974
    invoke-virtual {v0, v4}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->playTvVideo(Lcom/example/localcast/model/MediaItem;)V

    .line 975
    return-void

    .line 979
    :cond_9
    iget-object v5, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvConnected:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Boolean;

    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v5

    if-eqz v5, :cond_c

    .line 980
    nop

    .line 981
    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getVideoId()Ljava/lang/String;

    move-result-object v9

    .line 982
    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getVideoName()Ljava/lang/String;

    move-result-object v10

    .line 983
    sget-object v11, Lcom/example/localcast/model/MediaType;->VIDEO:Lcom/example/localcast/model/MediaType;

    .line 984
    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getSizeBytes()J

    move-result-wide v12

    .line 985
    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getDurationMs()J

    move-result-wide v14

    .line 986
    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getResolution()Ljava/lang/String;

    move-result-object v5

    check-cast v5, Ljava/lang/CharSequence;

    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    move-result v8

    if-nez v8, :cond_a

    move v6, v7

    :cond_a
    if-eqz v6, :cond_b

    .line 1380
    const/4 v5, 0x0

    .line 986
    .local v5, "$i$a$-ifEmpty-LocalCastViewModel$playContinueWatching$item$1\\5\\986\\0":I
    nop

    .end local v5    # "$i$a$-ifEmpty-LocalCastViewModel$playContinueWatching$item$1\\5\\986\\0":I
    const-string v5, "1080p"

    :cond_b
    move-object/from16 v16, v5

    check-cast v16, Ljava/lang/String;

    .line 987
    nop

    .line 980
    nop

    .line 988
    invoke-virtual {v2}, Lcom/example/localcast/model/PlaybackProgress;->getThumbnailUri()Ljava/lang/String;

    move-result-object v20

    .line 980
    new-instance v8, Lcom/example/localcast/model/MediaItem;

    const-string v17, "video/mp4"

    const/16 v18, 0x0

    const/16 v19, 0x0

    const/16 v21, 0x0

    const/16 v22, 0x0

    const/16 v23, 0x0

    const/16 v24, 0x0

    const/16 v25, 0x0

    const/16 v26, 0x0

    const-wide/16 v27, 0x0

    const v29, 0x1fd80

    const/16 v30, 0x0

    invoke-direct/range {v8 .. v30}, Lcom/example/localcast/model/MediaItem;-><init>(Ljava/lang/String;Ljava/lang/String;Lcom/example/localcast/model/MediaType;JJLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;JILkotlin/jvm/internal/DefaultConstructorMarker;)V

    .line 990
    .local v8, "item":Lcom/example/localcast/model/MediaItem;
    invoke-virtual {v0, v8}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->playTvVideo(Lcom/example/localcast/model/MediaItem;)V

    .end local v8    # "item":Lcom/example/localcast/model/MediaItem;
    goto :goto_5

    .line 992
    :cond_c
    invoke-interface {v3}, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;

    .line 994
    :goto_5
    return-void
.end method

.method public final playTrack(Lcom/example/localcast/model/MediaItem;)V
    .locals 2
    .param p1, "track"    # Lcom/example/localcast/model/MediaItem;

    const-string v0, "track"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 619
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_currentTrack:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 620
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPlayingMusic:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 621
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_musicProgressSec:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 622
    invoke-direct {p0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->startMusicTimer()V

    .line 623
    return-void
.end method

.method public final playTvVideo(Lcom/example/localcast/model/MediaItem;)V
    .locals 2
    .param p1, "item"    # Lcom/example/localcast/model/MediaItem;

    const-string v0, "item"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 999
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    sget-object v1, Lcom/example/localcast/viewmodel/TvScreen;->PLAYER:Lcom/example/localcast/viewmodel/TvScreen;

    if-eq v0, v1, :cond_0

    .line 1000
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lcom/example/localcast/viewmodel/TvScreen;

    iput-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->previousTvScreen:Lcom/example/localcast/viewmodel/TvScreen;

    .line 1002
    :cond_0
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activeTvVideo:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 1003
    sget-object v0, Lcom/example/localcast/viewmodel/TvScreen;->PLAYER:Lcom/example/localcast/viewmodel/TvScreen;

    invoke-virtual {p0, v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->navigateTv(Lcom/example/localcast/viewmodel/TvScreen;)V

    .line 1004
    return-void
.end method

.method public final prevPhoto(I)V
    .locals 2
    .param p1, "total"    # I

    .line 688
    if-lez p1, :cond_1

    .line 689
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    move-result v1

    if-gtz v1, :cond_0

    add-int/lit8 v1, p1, -0x1

    goto :goto_0

    :cond_0
    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Number;

    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    move-result v1

    add-int/lit8 v1, v1, -0x1

    :goto_0
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 691
    :cond_1
    return-void
.end method

.method public final prevTrack()V
    .locals 13

    .line 643
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_appMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    sget-object v1, Lcom/example/localcast/model/AppMode;->TV_RECEIVER:Lcom/example/localcast/model/AppMode;

    const/4 v2, 0x0

    const/4 v3, 0x1

    if-ne v0, v1, :cond_3

    .line 644
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvMediaList:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Iterable;

    .local v0, "$this$filter\\1":Ljava/lang/Iterable;
    const/4 v1, 0x0

    .line 1459
    .local v1, "$i$f$filter\\1\\644":I
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    check-cast v4, Ljava/util/Collection;

    .local v4, "destination\\2":Ljava/util/Collection;
    move-object v5, v0

    .local v5, "$this$filterTo\\2":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 1460
    .local v6, "$i$f$filterTo\\2\\1459":I
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :cond_0
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_2

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    .local v8, "element\\2":Ljava/lang/Object;
    move-object v9, v8

    check-cast v9, Lcom/example/localcast/model/MediaItem;

    .local v9, "it\\3":Lcom/example/localcast/model/MediaItem;
    const/4 v10, 0x0

    .line 644
    .local v10, "$i$a$-filter-LocalCastViewModel$prevTrack$list$1\\3\\1460\\0":I
    invoke-virtual {v9}, Lcom/example/localcast/model/MediaItem;->getType()Lcom/example/localcast/model/MediaType;

    move-result-object v11

    sget-object v12, Lcom/example/localcast/model/MediaType;->AUDIO:Lcom/example/localcast/model/MediaType;

    if-ne v11, v12, :cond_1

    move v9, v3

    goto :goto_1

    :cond_1
    move v9, v2

    .line 1460
    .end local v9    # "it\\3":Lcom/example/localcast/model/MediaItem;
    .end local v10    # "$i$a$-filter-LocalCastViewModel$prevTrack$list$1\\3\\1460\\0":I
    :goto_1
    if-eqz v9, :cond_0

    invoke-interface {v4, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 1461
    .end local v8    # "element\\2":Ljava/lang/Object;
    :cond_2
    nop

    .end local v4    # "destination\\2":Ljava/util/Collection;
    .end local v5    # "$this$filterTo\\2":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filterTo\\2\\1459":I
    move-object v2, v4

    check-cast v2, Ljava/util/List;

    .line 1459
    nop

    .end local v0    # "$this$filter\\1":Ljava/lang/Iterable;
    .end local v1    # "$i$f$filter\\1\\644":I
    goto :goto_4

    .line 646
    :cond_3
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v0}, Lcom/example/localcast/storage/MediaRepository;->getMediaItems()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v0

    invoke-interface {v0}, Lkotlinx/coroutines/flow/StateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Iterable;

    .local v0, "$this$filter\\4":Ljava/lang/Iterable;
    const/4 v1, 0x0

    .line 1462
    .local v1, "$i$f$filter\\4\\646":I
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    check-cast v4, Ljava/util/Collection;

    .local v4, "destination\\5":Ljava/util/Collection;
    move-object v5, v0

    .local v5, "$this$filterTo\\5":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 1463
    .local v6, "$i$f$filterTo\\5\\1462":I
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :cond_4
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_6

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    .local v8, "element\\5":Ljava/lang/Object;
    move-object v9, v8

    check-cast v9, Lcom/example/localcast/model/MediaItem;

    .local v9, "it\\6":Lcom/example/localcast/model/MediaItem;
    const/4 v10, 0x0

    .line 646
    .local v10, "$i$a$-filter-LocalCastViewModel$prevTrack$list$2\\6\\1463\\0":I
    invoke-virtual {v9}, Lcom/example/localcast/model/MediaItem;->getType()Lcom/example/localcast/model/MediaType;

    move-result-object v11

    sget-object v12, Lcom/example/localcast/model/MediaType;->AUDIO:Lcom/example/localcast/model/MediaType;

    if-ne v11, v12, :cond_5

    move v9, v3

    goto :goto_3

    :cond_5
    move v9, v2

    .line 1463
    .end local v9    # "it\\6":Lcom/example/localcast/model/MediaItem;
    .end local v10    # "$i$a$-filter-LocalCastViewModel$prevTrack$list$2\\6\\1463\\0":I
    :goto_3
    if-eqz v9, :cond_4

    invoke-interface {v4, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_2

    .line 1464
    .end local v8    # "element\\5":Ljava/lang/Object;
    :cond_6
    nop

    .end local v4    # "destination\\5":Ljava/util/Collection;
    .end local v5    # "$this$filterTo\\5":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filterTo\\5\\1462":I
    move-object v2, v4

    check-cast v2, Ljava/util/List;

    .line 1462
    nop

    .line 643
    .end local v0    # "$this$filter\\4":Ljava/lang/Iterable;
    .end local v1    # "$i$f$filter\\4\\646":I
    :goto_4
    nop

    .line 648
    .local v2, "list":Ljava/util/List;
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_7

    return-void

    .line 649
    :cond_7
    move-object v0, v2

    .local v0, "$this$indexOfFirst\\7":Ljava/util/List;
    const/4 v1, 0x0

    .line 1465
    .local v1, "$i$f$indexOfFirst\\7\\649":I
    const/4 v4, 0x0

    .line 1466
    .local v4, "index\\7":I
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v5

    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_a

    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v6

    .line 1467
    .local v6, "item\\7":Ljava/lang/Object;
    move-object v7, v6

    check-cast v7, Lcom/example/localcast/model/MediaItem;

    .local v7, "it\\8":Lcom/example/localcast/model/MediaItem;
    const/4 v8, 0x0

    .line 649
    .local v8, "$i$a$-indexOfFirst-LocalCastViewModel$prevTrack$currentIdx$1\\8\\1467\\0":I
    invoke-virtual {v7}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v9

    iget-object v10, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_currentTrack:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v10}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Lcom/example/localcast/model/MediaItem;

    if-eqz v10, :cond_8

    invoke-virtual {v10}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v10

    goto :goto_6

    :cond_8
    const/4 v10, 0x0

    :goto_6
    invoke-static {v9, v10}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v7

    .line 1467
    .end local v7    # "it\\8":Lcom/example/localcast/model/MediaItem;
    .end local v8    # "$i$a$-indexOfFirst-LocalCastViewModel$prevTrack$currentIdx$1\\8\\1467\\0":I
    if-eqz v7, :cond_9

    .line 1468
    goto :goto_7

    .line 1469
    :cond_9
    nop

    .end local v6    # "item\\7":Ljava/lang/Object;
    add-int/lit8 v4, v4, 0x1

    goto :goto_5

    .line 1471
    :cond_a
    const/4 v5, -0x1

    move v4, v5

    .line 649
    .end local v0    # "$this$indexOfFirst\\7":Ljava/util/List;
    .end local v1    # "$i$f$indexOfFirst\\7\\649":I
    .end local v4    # "index\\7":I
    :goto_7
    nop

    .line 650
    .local v4, "currentIdx":I
    if-gtz v4, :cond_b

    invoke-interface {v2}, Ljava/util/List;->size()I

    move-result v0

    sub-int/2addr v0, v3

    goto :goto_8

    :cond_b
    add-int/lit8 v0, v4, -0x1

    .line 651
    .local v0, "prevIdx":I
    :goto_8
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    const-string v3, "get(...)"

    invoke-static {v1, v3}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v1, Lcom/example/localcast/model/MediaItem;

    invoke-virtual {p0, v1}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->playTrack(Lcom/example/localcast/model/MediaItem;)V

    .line 652
    return-void
.end method

.method public final refreshMediaFiles()V
    .locals 7

    .line 528
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v1

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$refreshMediaFiles$1;

    const/4 v2, 0x0

    invoke-direct {v0, p0, v2}, Lcom/example/localcast/viewmodel/LocalCastViewModel$refreshMediaFiles$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v4, v0

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v3, 0x0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 537
    return-void
.end method

.method public final refreshWifiState()V
    .locals 30

    .line 344
    :try_start_0
    sget-object v0, Lcom/example/localcast/network/LocalNetworkManager;->INSTANCE:Lcom/example/localcast/network/LocalNetworkManager;

    invoke-virtual {v0}, Lcom/example/localcast/network/LocalNetworkManager;->getPrimaryIpAddress()Ljava/lang/String;

    move-result-object v0

    .line 345
    .local v0, "primaryIp":Ljava/lang/String;
    sget-object v1, Lcom/example/localcast/network/LocalNetworkManager;->INSTANCE:Lcom/example/localcast/network/LocalNetworkManager;

    invoke-virtual {v1}, Lcom/example/localcast/network/LocalNetworkManager;->getLocalIpAddresses()Ljava/util/List;

    move-result-object v1

    .line 346
    .local v1, "interfaces":Ljava/util/List;
    move-object v2, v1

    check-cast v2, Ljava/lang/Iterable;

    .local v2, "$this$any\\1":Ljava/lang/Iterable;
    const/4 v3, 0x0

    .line 1403
    .local v3, "$i$f$any\\1\\346":I
    instance-of v4, v2, Ljava/util/Collection;

    const/4 v5, 0x1

    const/4 v6, 0x0

    if-eqz v4, :cond_0

    move-object v4, v2

    check-cast v4, Ljava/util/Collection;

    invoke-interface {v4}, Ljava/util/Collection;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_0

    move v2, v6

    goto :goto_0

    .line 1404
    :cond_0
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v4

    :cond_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_2

    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    .local v7, "element\\1":Ljava/lang/Object;
    move-object v8, v7

    check-cast v8, Lcom/example/localcast/network/LocalNetworkManager$NetworkInterfaceInfo;

    .local v8, "it\\2":Lcom/example/localcast/network/LocalNetworkManager$NetworkInterfaceInfo;
    const/4 v9, 0x0

    .line 346
    .local v9, "$i$a$-any-LocalCastViewModel$refreshWifiState$isHotspot$1\\2\\1404\\0":I
    invoke-virtual {v8}, Lcom/example/localcast/network/LocalNetworkManager$NetworkInterfaceInfo;->isHotspot()Z

    move-result v8

    .line 1404
    .end local v8    # "it\\2":Lcom/example/localcast/network/LocalNetworkManager$NetworkInterfaceInfo;
    .end local v9    # "$i$a$-any-LocalCastViewModel$refreshWifiState$isHotspot$1\\2\\1404\\0":I
    if-eqz v8, :cond_1

    move v2, v5

    goto :goto_0

    .line 1405
    .end local v7    # "element\\1":Ljava/lang/Object;
    :cond_2
    move v2, v6

    .line 346
    .end local v2    # "$this$any\\1":Ljava/lang/Iterable;
    .end local v3    # "$i$f$any\\1\\346":I
    :goto_0
    nop

    .line 347
    .local v2, "isHotspot":Z
    nop

    .line 348
    const/4 v3, 0x2

    const/4 v4, 0x0

    if-eqz v2, :cond_3

    const-string v7, "LocalCast Hotspot (AP)"

    goto :goto_2

    .line 349
    :cond_3
    const-string v7, "192.168.43"

    invoke-static {v0, v7, v6, v3, v4}, Lkotlin/text/StringsKt;->startsWith$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_4

    const-string v7, "LocalCast Phone Hotspot"

    goto :goto_2

    .line 350
    :cond_4
    move-object v7, v0

    check-cast v7, Ljava/lang/CharSequence;

    invoke-interface {v7}, Ljava/lang/CharSequence;->length()I

    move-result v7

    if-lez v7, :cond_5

    move v7, v5

    goto :goto_1

    :cond_5
    move v7, v6

    :goto_1
    if-eqz v7, :cond_6

    const-string v7, "127.0.0.1"

    invoke-static {v0, v7}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v7

    if-nez v7, :cond_6

    const-string v7, "Home_WiFi_5G"

    goto :goto_2

    .line 351
    :cond_6
    const-string v7, "LocalCast Direct Wi-Fi"

    .line 347
    :goto_2
    move-object v9, v7

    .line 353
    .local v9, "name":Ljava/lang/String;
    move-object/from16 v7, p0

    iget-object v8, v7, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_wifiState:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v8, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/16 v26, 0x0

    .line 1406
    .local v26, "$i$f$update\\3\\353":I
    :goto_3
    nop

    .line 1407
    invoke-interface {v8}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v10

    .line 1408
    .local v10, "prevValue\\3":Ljava/lang/Object;
    move-object v11, v8

    .end local v8    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v11, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    move-object v8, v10

    check-cast v8, Lcom/example/localcast/model/WifiState;

    .local v8, "it\\4":Lcom/example/localcast/model/WifiState;
    const/16 v27, 0x0

    .line 354
    .local v27, "$i$a$-update-LocalCastViewModel$refreshWifiState$1\\4\\1408\\0":I
    nop

    .line 355
    nop

    .line 354
    nop

    .line 356
    move-object v12, v0

    check-cast v12, Ljava/lang/CharSequence;

    invoke-interface {v12}, Ljava/lang/CharSequence;->length()I

    move-result v13

    if-nez v13, :cond_7

    move v13, v5

    goto :goto_4

    :cond_7
    move v13, v6

    :goto_4
    if-eqz v13, :cond_8

    .line 1380
    const/4 v12, 0x0

    .line 356
    .local v12, "$i$a$-ifEmpty-LocalCastViewModel$refreshWifiState$1$1\\5\\356\\4":I
    nop

    .end local v12    # "$i$a$-ifEmpty-LocalCastViewModel$refreshWifiState$1$1\\5\\356\\4":I
    const-string v12, "192.168.1.100"

    :cond_8
    move-object v15, v12

    check-cast v15, Ljava/lang/String;

    .line 357
    move-object v12, v0

    check-cast v12, Ljava/lang/CharSequence;

    const-string v13, "."

    move-object v14, v13

    check-cast v14, Ljava/lang/CharSequence;

    invoke-static {v12, v14, v6, v3, v4}, Lkotlin/text/StringsKt;->contains$default(Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z

    move-result v12

    if-eqz v12, :cond_9

    invoke-static {v0, v13, v4, v3, v4}, Lkotlin/text/StringsKt;->substringBeforeLast$default(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)Ljava/lang/String;

    move-result-object v12

    new-instance v13, Ljava/lang/StringBuilder;

    invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v13, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    const-string v13, ".1"

    invoke-virtual {v12, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v12

    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v12

    goto :goto_5

    :cond_9
    const-string v12, "192.168.1.1"

    :goto_5
    move-object/from16 v16, v12

    .line 354
    const/16 v24, 0x7f3e

    const/16 v25, 0x0

    move-object v12, v10

    .end local v10    # "prevValue\\3":Ljava/lang/Object;
    .local v12, "prevValue\\3":Ljava/lang/Object;
    const/4 v10, 0x0

    move-object v13, v11

    .end local v11    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v13, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v11, 0x0

    move-object v14, v12

    .end local v12    # "prevValue\\3":Ljava/lang/Object;
    .local v14, "prevValue\\3":Ljava/lang/Object;
    const/4 v12, 0x0

    move-object/from16 v17, v13

    .end local v13    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v17, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v13, 0x0

    move-object/from16 v18, v14

    .end local v14    # "prevValue\\3":Ljava/lang/Object;
    .local v18, "prevValue\\3":Ljava/lang/Object;
    const/4 v14, 0x0

    move-object/from16 v19, v17

    .end local v17    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v19, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/16 v17, 0x0

    move-object/from16 v20, v18

    .end local v18    # "prevValue\\3":Ljava/lang/Object;
    .local v20, "prevValue\\3":Ljava/lang/Object;
    const/16 v18, 0x0

    move-object/from16 v21, v19

    .end local v19    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v21, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/16 v19, 0x0

    move-object/from16 v22, v20

    .end local v20    # "prevValue\\3":Ljava/lang/Object;
    .local v22, "prevValue\\3":Ljava/lang/Object;
    const/16 v20, 0x0

    move-object/from16 v23, v21

    .end local v21    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v23, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/16 v21, 0x0

    move-object/from16 v28, v22

    .end local v22    # "prevValue\\3":Ljava/lang/Object;
    .local v28, "prevValue\\3":Ljava/lang/Object;
    const/16 v22, 0x0

    move-object/from16 v29, v23

    .end local v23    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v29, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/16 v23, 0x0

    move-object/from16 v4, v28

    move-object/from16 v3, v29

    .end local v28    # "prevValue\\3":Ljava/lang/Object;
    .end local v29    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v3, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v4, "prevValue\\3":Ljava/lang/Object;
    invoke-static/range {v8 .. v25}, Lcom/example/localcast/model/WifiState;->copy$default(Lcom/example/localcast/model/WifiState;Ljava/lang/String;Ljava/lang/String;IILjava/lang/String;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZFFIIILjava/lang/Object;)Lcom/example/localcast/model/WifiState;

    move-result-object v10

    .line 358
    nop

    .line 1408
    .end local v8    # "it\\4":Lcom/example/localcast/model/WifiState;
    .end local v27    # "$i$a$-update-LocalCastViewModel$refreshWifiState$1\\4\\1408\\0":I
    nop

    .line 1409
    .local v10, "nextValue\\3":Ljava/lang/Object;
    invoke-interface {v3, v4, v10}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_a

    .line 1410
    nop

    .line 360
    .end local v3    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v4    # "prevValue\\3":Ljava/lang/Object;
    .end local v10    # "nextValue\\3":Ljava/lang/Object;
    .end local v26    # "$i$f$update\\3\\353":I
    return-void

    .line 1409
    .restart local v3    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .restart local v4    # "prevValue\\3":Ljava/lang/Object;
    .restart local v10    # "nextValue\\3":Ljava/lang/Object;
    .restart local v26    # "$i$f$update\\3\\353":I
    :cond_a
    move-object v8, v3

    const/4 v3, 0x2

    const/4 v4, 0x0

    goto/16 :goto_3
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    return-void

    :catch_0
    move-exception v0

    const-string v1, "LocalCastVM"

    const-string v2, "Safe catch: refreshWifiState error"

    invoke-static {v1, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    return-void
.end method

.method public final regeneratePin()Ljava/lang/String;
    .locals 19

    .line 590
    move-object/from16 v0, p0

    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {v1}, Lcom/example/localcast/network/LocalNanoHttpServer;->generateNewPin()Ljava/lang/String;

    move-result-object v7

    .line 591
    .local v7, "newPin":Ljava/lang/String;
    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/16 v16, 0x0

    .line 1431
    .local v16, "$i$f$update\\1\\591":I
    :goto_0
    nop

    .line 1432
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v2

    .line 1433
    .local v2, "prevValue\\1":Ljava/lang/Object;
    move-object v3, v2

    .end local v2    # "prevValue\\1":Ljava/lang/Object;
    .local v3, "prevValue\\1":Ljava/lang/Object;
    move-object v2, v3

    check-cast v2, Lcom/example/localcast/model/ServerInfo;

    .local v2, "it\\2":Lcom/example/localcast/model/ServerInfo;
    const/16 v17, 0x0

    .line 591
    .local v17, "$i$a$-update-LocalCastViewModel$regeneratePin$1\\2\\1433\\0":I
    const/16 v14, 0x7ef

    const/4 v15, 0x0

    move-object v4, v3

    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .local v4, "prevValue\\1":Ljava/lang/Object;
    const/4 v3, 0x0

    move-object v5, v4

    .end local v4    # "prevValue\\1":Ljava/lang/Object;
    .local v5, "prevValue\\1":Ljava/lang/Object;
    const/4 v4, 0x0

    move-object v6, v5

    .end local v5    # "prevValue\\1":Ljava/lang/Object;
    .local v6, "prevValue\\1":Ljava/lang/Object;
    const/4 v5, 0x0

    move-object v8, v6

    .end local v6    # "prevValue\\1":Ljava/lang/Object;
    .local v8, "prevValue\\1":Ljava/lang/Object;
    const/4 v6, 0x0

    move-object v9, v8

    .end local v8    # "prevValue\\1":Ljava/lang/Object;
    .local v9, "prevValue\\1":Ljava/lang/Object;
    const/4 v8, 0x0

    move-object v10, v9

    .end local v9    # "prevValue\\1":Ljava/lang/Object;
    .local v10, "prevValue\\1":Ljava/lang/Object;
    const/4 v9, 0x0

    move-object v11, v10

    .end local v10    # "prevValue\\1":Ljava/lang/Object;
    .local v11, "prevValue\\1":Ljava/lang/Object;
    const/4 v10, 0x0

    move-object v12, v11

    .end local v11    # "prevValue\\1":Ljava/lang/Object;
    .local v12, "prevValue\\1":Ljava/lang/Object;
    const/4 v11, 0x0

    move-object v13, v12

    .end local v12    # "prevValue\\1":Ljava/lang/Object;
    .local v13, "prevValue\\1":Ljava/lang/Object;
    const/4 v12, 0x0

    move-object/from16 v18, v13

    .end local v13    # "prevValue\\1":Ljava/lang/Object;
    .local v18, "prevValue\\1":Ljava/lang/Object;
    const/4 v13, 0x0

    move-object/from16 v0, v18

    .end local v18    # "prevValue\\1":Ljava/lang/Object;
    .local v0, "prevValue\\1":Ljava/lang/Object;
    invoke-static/range {v2 .. v15}, Lcom/example/localcast/model/ServerInfo;->copy$default(Lcom/example/localcast/model/ServerInfo;Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/ServerInfo;

    move-result-object v2

    .line 1433
    .end local v2    # "it\\2":Lcom/example/localcast/model/ServerInfo;
    .end local v17    # "$i$a$-update-LocalCastViewModel$regeneratePin$1\\2\\1433\\0":I
    nop

    .line 1434
    .local v2, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v0, v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_0

    .line 1435
    nop

    .line 592
    .end local v0    # "prevValue\\1":Ljava/lang/Object;
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v2    # "nextValue\\1":Ljava/lang/Object;
    .end local v16    # "$i$f$update\\1\\591":I
    return-object v7

    .line 1434
    .restart local v0    # "prevValue\\1":Ljava/lang/Object;
    .restart local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .restart local v2    # "nextValue\\1":Ljava/lang/Object;
    .restart local v16    # "$i$f$update\\1\\591":I
    :cond_0
    move-object/from16 v0, p0

    goto :goto_0
.end method

.method public final requestOneClickPairing(Lcom/example/localcast/network/DiscoveredServer;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;)V
    .locals 8
    .param p1, "phone"    # Lcom/example/localcast/network/DiscoveredServer;
    .param p2, "onConnected"    # Lkotlin/jvm/functions/Function0;
    .param p3, "onError"    # Lkotlin/jvm/functions/Function1;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lcom/example/localcast/network/DiscoveredServer;",
            "Lkotlin/jvm/functions/Function0<",
            "Lkotlin/Unit;",
            ">;",
            "Lkotlin/jvm/functions/Function1<",
            "-",
            "Ljava/lang/String;",
            "Lkotlin/Unit;",
            ">;)V"
        }
    .end annotation

    const-string v0, "phone"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onConnected"

    invoke-static {p2, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "onError"

    invoke-static {p3, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 732
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v1

    new-instance v2, Lcom/example/localcast/viewmodel/LocalCastViewModel$requestOneClickPairing$3;

    const/4 v7, 0x0

    move-object v3, p0

    move-object v4, p1

    move-object v6, p2

    move-object v5, p3

    .end local p1    # "phone":Lcom/example/localcast/network/DiscoveredServer;
    .end local p2    # "onConnected":Lkotlin/jvm/functions/Function0;
    .end local p3    # "onError":Lkotlin/jvm/functions/Function1;
    .local v4, "phone":Lcom/example/localcast/network/DiscoveredServer;
    .local v5, "onError":Lkotlin/jvm/functions/Function1;
    .local v6, "onConnected":Lkotlin/jvm/functions/Function0;
    invoke-direct/range {v2 .. v7}, Lcom/example/localcast/viewmodel/LocalCastViewModel$requestOneClickPairing$3;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lcom/example/localcast/network/DiscoveredServer;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function0;Lkotlin/coroutines/Continuation;)V

    .end local v4    # "phone":Lcom/example/localcast/network/DiscoveredServer;
    .end local v5    # "onError":Lkotlin/jvm/functions/Function1;
    .end local v6    # "onConnected":Lkotlin/jvm/functions/Function0;
    .restart local p1    # "phone":Lcom/example/localcast/network/DiscoveredServer;
    .restart local p2    # "onConnected":Lkotlin/jvm/functions/Function0;
    .restart local p3    # "onError":Lkotlin/jvm/functions/Function1;
    move-object v4, v2

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v2, 0x0

    const/4 v3, 0x0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 796
    return-void
.end method

.method public final requestTvBatteryOptimization(Landroid/content/Context;)V
    .locals 1
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1309
    sget-object v0, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->INSTANCE:Lcom/example/localcast/remote/TvBackgroundPermissionManager;

    invoke-virtual {v0, p1}, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->requestIgnoreBatteryOptimization(Landroid/content/Context;)V

    .line 1310
    return-void
.end method

.method public final resetGamepadCustomization()V
    .locals 8

    .line 1349
    new-instance v0, Lcom/example/localcast/viewmodel/GamepadCustomization;

    const/16 v6, 0x1f

    const/4 v7, 0x0

    const/4 v1, 0x0

    const/4 v2, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    const/4 v5, 0x0

    invoke-direct/range {v0 .. v7}, Lcom/example/localcast/viewmodel/GamepadCustomization;-><init>(FFFFFILkotlin/jvm/internal/DefaultConstructorMarker;)V

    invoke-virtual {p0, v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->saveGamepadCustomization(Lcom/example/localcast/viewmodel/GamepadCustomization;)V

    .line 1350
    return-void
.end method

.method public final runDiagnostics()V
    .locals 7

    .line 1081
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v1

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$runDiagnostics$1;

    const/4 v2, 0x0

    invoke-direct {v0, p0, v2}, Lcom/example/localcast/viewmodel/LocalCastViewModel$runDiagnostics$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v4, v0

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v3, 0x0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 1103
    return-void
.end method

.method public final runWifiSpeedTest()V
    .locals 8

    .line 363
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->speedTestJob:Lkotlinx/coroutines/Job;

    const/4 v1, 0x0

    if-eqz v0, :cond_0

    const/4 v2, 0x1

    invoke-static {v0, v1, v2, v1}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 364
    :cond_0
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v2

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$runWifiSpeedTest$1;

    invoke-direct {v0, p0, v1}, Lcom/example/localcast/viewmodel/LocalCastViewModel$runWifiSpeedTest$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v5, v0

    check-cast v5, Lkotlin/jvm/functions/Function2;

    const/4 v6, 0x3

    const/4 v7, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    invoke-static/range {v2 .. v7}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->speedTestJob:Lkotlinx/coroutines/Job;

    .line 388
    return-void
.end method

.method public final saveGamepadCustomization(Lcom/example/localcast/viewmodel/GamepadCustomization;)V
    .locals 3
    .param p1, "customization"    # Lcom/example/localcast/viewmodel/GamepadCustomization;

    const-string v0, "customization"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1338
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_gamepadCustomization:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 1339
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 1340
    const-string v1, "gamepad_overall_scale"

    invoke-virtual {p1}, Lcom/example/localcast/viewmodel/GamepadCustomization;->getOverallScale()F

    move-result v2

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 1341
    const-string v1, "gamepad_vertical_offset"

    invoke-virtual {p1}, Lcom/example/localcast/viewmodel/GamepadCustomization;->getVerticalOffset()F

    move-result v2

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 1342
    const-string v1, "gamepad_dpad_scale"

    invoke-virtual {p1}, Lcom/example/localcast/viewmodel/GamepadCustomization;->getDpadScale()F

    move-result v2

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 1343
    const-string v1, "gamepad_action_scale"

    invoke-virtual {p1}, Lcom/example/localcast/viewmodel/GamepadCustomization;->getActionScale()F

    move-result v2

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 1344
    const-string v1, "gamepad_stick_scale"

    invoke-virtual {p1}, Lcom/example/localcast/viewmodel/GamepadCustomization;->getStickScale()F

    move-result v2

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 1345
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 1346
    return-void
.end method

.method public final savePlaybackPosition(Lcom/example/localcast/model/MediaItem;JJ)V
    .locals 26
    .param p1, "item"    # Lcom/example/localcast/model/MediaItem;
    .param p2, "positionMs"    # J
    .param p4, "durationMs"    # J

    move-object/from16 v0, p0

    move-wide/from16 v1, p2

    const-string v3, "item"

    move-object/from16 v4, p1

    invoke-static {v4, v3}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 901
    const-wide/16 v5, 0x0

    cmp-long v3, v1, v5

    if-gtz v3, :cond_0

    return-void

    .line 902
    :cond_0
    invoke-static {v4}, Lcom/example/localcast/model/MediaModelsKt;->getVideoResumeKey(Lcom/example/localcast/model/MediaItem;)Ljava/lang/String;

    move-result-object v8

    .line 903
    .local v8, "key":Ljava/lang/String;
    cmp-long v3, p4, v5

    if-lez v3, :cond_1

    move-wide/from16 v13, p4

    goto :goto_0

    :cond_1
    invoke-virtual {v4}, Lcom/example/localcast/model/MediaItem;->getDurationMs()J

    move-result-wide v9

    move-wide v13, v9

    .line 904
    .local v13, "dur":J
    :goto_0
    cmp-long v3, v13, v5

    const/16 v22, 0x1

    const/16 v23, 0x0

    if-lez v3, :cond_2

    long-to-float v3, v1

    long-to-float v7, v13

    const v9, 0x3f733333    # 0.95f

    mul-float/2addr v7, v9

    cmpl-float v3, v3, v7

    if-ltz v3, :cond_2

    move/from16 v21, v22

    goto :goto_1

    :cond_2
    move/from16 v21, v23

    .line 906
    .local v21, "isCompleted":Z
    :goto_1
    nop

    .line 907
    nop

    .line 908
    invoke-virtual {v4}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v9

    .line 909
    invoke-virtual {v4}, Lcom/example/localcast/model/MediaItem;->getName()Ljava/lang/String;

    move-result-object v10

    .line 910
    if-eqz v21, :cond_3

    move-wide v11, v5

    goto :goto_2

    :cond_3
    move-wide v11, v1

    .line 911
    :goto_2
    nop

    .line 912
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v15

    .line 913
    invoke-virtual {v4}, Lcom/example/localcast/model/MediaItem;->getThumbnailUri()Ljava/lang/String;

    move-result-object v3

    if-nez v3, :cond_4

    invoke-virtual {v4}, Lcom/example/localcast/model/MediaItem;->getContentUri()Ljava/lang/String;

    move-result-object v3

    :cond_4
    move-object/from16 v17, v3

    .line 914
    invoke-virtual {v4}, Lcom/example/localcast/model/MediaItem;->getResolution()Ljava/lang/String;

    move-result-object v3

    check-cast v3, Ljava/lang/CharSequence;

    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    move-result v5

    if-nez v5, :cond_5

    move/from16 v5, v22

    goto :goto_3

    :cond_5
    move/from16 v5, v23

    :goto_3
    if-eqz v5, :cond_6

    .line 1380
    const/4 v3, 0x0

    .line 914
    .local v3, "$i$a$-ifEmpty-LocalCastViewModel$savePlaybackPosition$record$1\\1\\914\\0":I
    nop

    .end local v3    # "$i$a$-ifEmpty-LocalCastViewModel$savePlaybackPosition$record$1\\1\\914\\0":I
    const-string v3, "1080p"

    :cond_6
    move-object/from16 v18, v3

    check-cast v18, Ljava/lang/String;

    .line 915
    invoke-virtual {v4}, Lcom/example/localcast/model/MediaItem;->getSizeBytes()J

    move-result-wide v19

    .line 916
    nop

    .line 906
    new-instance v7, Lcom/example/localcast/model/PlaybackProgress;

    invoke-direct/range {v7 .. v21}, Lcom/example/localcast/model/PlaybackProgress;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJJLjava/lang/String;Ljava/lang/String;JZ)V

    .line 919
    .local v7, "record":Lcom/example/localcast/model/PlaybackProgress;
    iget-object v3, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v3, "$this$update\\2":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v5, 0x0

    .line 1474
    .local v5, "$i$f$update\\2\\919":I
    :cond_7
    nop

    .line 1475
    invoke-interface {v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v6

    .line 1476
    .local v6, "prevValue\\2":Ljava/lang/Object;
    move-object v9, v6

    check-cast v9, Ljava/util/Map;

    .local v9, "current\\3":Ljava/util/Map;
    const/4 v10, 0x0

    .line 920
    .local v10, "$i$a$-update-LocalCastViewModel$savePlaybackPosition$1\\3\\1476\\0":I
    invoke-static {v8, v7}, Lkotlin/TuplesKt;->to(Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Pair;

    move-result-object v11

    invoke-static {v9, v11}, Lkotlin/collections/MapsKt;->plus(Ljava/util/Map;Lkotlin/Pair;)Ljava/util/Map;

    move-result-object v9

    .line 1476
    .end local v9    # "current\\3":Ljava/util/Map;
    .end local v10    # "$i$a$-update-LocalCastViewModel$savePlaybackPosition$1\\3\\1476\\0":I
    nop

    .line 1477
    .local v9, "nextValue\\2":Ljava/lang/Object;
    invoke-interface {v3, v6, v9}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_7

    .line 1478
    nop

    .line 922
    .end local v3    # "$this$update\\2":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v5    # "$i$f$update\\2\\919":I
    .end local v6    # "prevValue\\2":Ljava/lang/Object;
    .end local v9    # "nextValue\\2":Ljava/lang/Object;
    iget-object v3, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_continueWatchingList:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v5, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_playbackHistory:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/util/Map;

    invoke-interface {v5}, Ljava/util/Map;->values()Ljava/util/Collection;

    move-result-object v5

    check-cast v5, Ljava/lang/Iterable;

    .line 923
    nop

    .local v5, "$this$filter\\4":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 1479
    .local v6, "$i$f$filter\\4\\923":I
    new-instance v9, Ljava/util/ArrayList;

    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    check-cast v9, Ljava/util/Collection;

    .local v9, "destination\\5":Ljava/util/Collection;
    move-object v10, v5

    .local v10, "$this$filterTo\\5":Ljava/lang/Iterable;
    const/4 v11, 0x0

    .line 1480
    .local v11, "$i$f$filterTo\\5\\1479":I
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v12

    :cond_8
    :goto_4
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    move-result v15

    if-eqz v15, :cond_a

    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v15

    .local v15, "element\\5":Ljava/lang/Object;
    move-object/from16 v16, v15

    check-cast v16, Lcom/example/localcast/model/PlaybackProgress;

    .local v16, "it\\6":Lcom/example/localcast/model/PlaybackProgress;
    const/16 v17, 0x0

    .line 923
    .local v17, "$i$a$-filter-LocalCastViewModel$savePlaybackPosition$2\\6\\1480\\0":I
    invoke-virtual/range {v16 .. v16}, Lcom/example/localcast/model/PlaybackProgress;->getPositionMs()J

    move-result-wide v18

    const-wide/16 v24, 0x7d0

    cmp-long v18, v18, v24

    if-lez v18, :cond_9

    invoke-virtual/range {v16 .. v16}, Lcom/example/localcast/model/PlaybackProgress;->isCompleted()Z

    move-result v18

    if-nez v18, :cond_9

    move/from16 v16, v22

    goto :goto_5

    :cond_9
    move/from16 v16, v23

    .line 1480
    .end local v16    # "it\\6":Lcom/example/localcast/model/PlaybackProgress;
    .end local v17    # "$i$a$-filter-LocalCastViewModel$savePlaybackPosition$2\\6\\1480\\0":I
    :goto_5
    if-eqz v16, :cond_8

    invoke-interface {v9, v15}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_4

    .line 1481
    .end local v15    # "element\\5":Ljava/lang/Object;
    :cond_a
    nop

    .end local v9    # "destination\\5":Ljava/util/Collection;
    .end local v10    # "$this$filterTo\\5":Ljava/lang/Iterable;
    .end local v11    # "$i$f$filterTo\\5\\1479":I
    check-cast v9, Ljava/util/List;

    .line 1479
    nop

    .end local v5    # "$this$filter\\4":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filter\\4\\923":I
    check-cast v9, Ljava/lang/Iterable;

    .line 924
    nop

    .local v9, "$this$sortedByDescending\\7":Ljava/lang/Iterable;
    const/4 v5, 0x0

    .line 1482
    .local v5, "$i$f$sortedByDescending\\7\\924":I
    new-instance v6, Lcom/example/localcast/viewmodel/LocalCastViewModel$savePlaybackPosition$$inlined$sortedByDescending$1;

    invoke-direct {v6}, Lcom/example/localcast/viewmodel/LocalCastViewModel$savePlaybackPosition$$inlined$sortedByDescending$1;-><init>()V

    check-cast v6, Ljava/util/Comparator;

    invoke-static {v9, v6}, Lkotlin/collections/CollectionsKt;->sortedWith(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;

    move-result-object v5

    .line 922
    .end local v5    # "$i$f$sortedByDescending\\7\\924":I
    .end local v9    # "$this$sortedByDescending\\7":Ljava/lang/Iterable;
    invoke-interface {v3, v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 926
    move-object v3, v0

    check-cast v3, Landroidx/lifecycle/ViewModel;

    invoke-static {v3}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v15

    invoke-static {}, Lkotlinx/coroutines/Dispatchers;->getIO()Lkotlinx/coroutines/CoroutineDispatcher;

    move-result-object v3

    move-object/from16 v16, v3

    check-cast v16, Lkotlin/coroutines/CoroutineContext;

    new-instance v3, Lcom/example/localcast/viewmodel/LocalCastViewModel$savePlaybackPosition$4;

    const/4 v5, 0x0

    invoke-direct {v3, v0, v7, v5}, Lcom/example/localcast/viewmodel/LocalCastViewModel$savePlaybackPosition$4;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lcom/example/localcast/model/PlaybackProgress;Lkotlin/coroutines/Continuation;)V

    move-object/from16 v18, v3

    check-cast v18, Lkotlin/jvm/functions/Function2;

    const/16 v19, 0x2

    const/16 v20, 0x0

    const/16 v17, 0x0

    invoke-static/range {v15 .. v20}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 931
    return-void
.end method

.method public final scanForPhones()V
    .locals 7

    .line 806
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v1

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$scanForPhones$1;

    const/4 v2, 0x0

    invoke-direct {v0, p0, v2}, Lcom/example/localcast/viewmodel/LocalCastViewModel$scanForPhones$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v4, v0

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v3, 0x0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 817
    return-void
.end method

.method public final seekMusic(F)V
    .locals 4
    .param p1, "fraction"    # F

    .line 655
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_currentTrack:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lcom/example/localcast/model/MediaItem;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Lcom/example/localcast/model/MediaItem;->getDurationMs()J

    move-result-wide v0

    goto :goto_0

    :cond_0
    const-wide/32 v0, 0x2bf20

    :goto_0
    long-to-float v0, v0

    const/high16 v1, 0x447a0000    # 1000.0f

    div-float/2addr v0, v1

    .line 656
    .local v0, "dur":F
    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_musicProgressSec:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v2, 0x0

    const/high16 v3, 0x3f800000    # 1.0f

    invoke-static {p1, v2, v3}, Lkotlin/ranges/RangesKt;->coerceIn(FFF)F

    move-result v2

    mul-float/2addr v2, v0

    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    move-result-object v2

    invoke-interface {v1, v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 657
    return-void
.end method

.method public final selectDeviceType(Lcom/example/localcast/model/AppMode;)V
    .locals 3
    .param p1, "mode"    # Lcom/example/localcast/model/AppMode;

    const-string v0, "mode"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 491
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_appMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 492
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->prefs:Landroid/content/SharedPreferences;

    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 493
    const-string v1, "localcast_role_configured"

    const/4 v2, 0x1

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 494
    const-string v1, "localcast_saved_mode"

    invoke-virtual {p1}, Lcom/example/localcast/model/AppMode;->name()Ljava/lang/String;

    move-result-object v2

    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    move-result-object v0

    .line 495
    invoke-interface {v0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 497
    sget-object v0, Lcom/example/localcast/model/AppMode;->PHONE_SENDER:Lcom/example/localcast/model/AppMode;

    if-ne p1, v0, :cond_0

    .line 498
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_mobileScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    sget-object v1, Lcom/example/localcast/viewmodel/MobileScreen;->DASHBOARD:Lcom/example/localcast/viewmodel/MobileScreen;

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 499
    invoke-virtual {p0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->refreshMediaFiles()V

    goto :goto_0

    .line 501
    :cond_0
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvScreen:Lkotlinx/coroutines/flow/MutableStateFlow;

    sget-object v1, Lcom/example/localcast/viewmodel/TvScreen;->WELCOME:Lcom/example/localcast/viewmodel/TvScreen;

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 502
    invoke-virtual {p0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->scanForPhones()V

    .line 504
    :goto_0
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 505
    return-void
.end method

.method public final selectPhoto(I)V
    .locals 2
    .param p1, "index"    # I

    .line 676
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_activePhotoIndex:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 677
    return-void
.end method

.method public final selectTvPhoto(I)V
    .locals 0
    .param p1, "index"    # I

    .line 679
    invoke-virtual {p0, p1}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->selectPhoto(I)V

    return-void
.end method

.method public final selectVpnServer(Lcom/example/localcast/model/VpnServer;)V
    .locals 19
    .param p1, "server"    # Lcom/example/localcast/model/VpnServer;

    move-object/from16 v0, p0

    const-string v1, "server"

    move-object/from16 v5, p1

    invoke-static {v5, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 309
    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v15, 0x0

    .line 1388
    .local v15, "$i$f$update\\1\\309":I
    :goto_0
    nop

    .line 1389
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v2

    .line 1390
    .local v2, "prevValue\\1":Ljava/lang/Object;
    move-object v3, v2

    .end local v2    # "prevValue\\1":Ljava/lang/Object;
    .local v3, "prevValue\\1":Ljava/lang/Object;
    move-object v2, v3

    check-cast v2, Lcom/example/localcast/model/VpnState;

    .local v2, "it\\2":Lcom/example/localcast/model/VpnState;
    const/16 v16, 0x0

    .line 309
    .local v16, "$i$a$-update-LocalCastViewModel$selectVpnServer$1\\2\\1390\\0":I
    const/16 v13, 0xfb

    const/4 v14, 0x0

    move-object v4, v3

    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .local v4, "prevValue\\1":Ljava/lang/Object;
    const/4 v3, 0x0

    move-object v6, v4

    .end local v4    # "prevValue\\1":Ljava/lang/Object;
    .local v6, "prevValue\\1":Ljava/lang/Object;
    const/4 v4, 0x0

    move-object v8, v6

    .end local v6    # "prevValue\\1":Ljava/lang/Object;
    .local v8, "prevValue\\1":Ljava/lang/Object;
    const-wide/16 v6, 0x0

    move-object v10, v8

    .end local v8    # "prevValue\\1":Ljava/lang/Object;
    .local v10, "prevValue\\1":Ljava/lang/Object;
    const-wide/16 v8, 0x0

    move-object v11, v10

    .end local v10    # "prevValue\\1":Ljava/lang/Object;
    .local v11, "prevValue\\1":Ljava/lang/Object;
    const/4 v10, 0x0

    move-object v12, v11

    .end local v11    # "prevValue\\1":Ljava/lang/Object;
    .local v12, "prevValue\\1":Ljava/lang/Object;
    const/4 v11, 0x0

    move-object/from16 v17, v12

    .end local v12    # "prevValue\\1":Ljava/lang/Object;
    .local v17, "prevValue\\1":Ljava/lang/Object;
    const/4 v12, 0x0

    move/from16 v18, v15

    move-object/from16 v15, v17

    .end local v17    # "prevValue\\1":Ljava/lang/Object;
    .local v15, "prevValue\\1":Ljava/lang/Object;
    .local v18, "$i$f$update\\1\\309":I
    invoke-static/range {v2 .. v14}, Lcom/example/localcast/model/VpnState;->copy$default(Lcom/example/localcast/model/VpnState;ZZLcom/example/localcast/model/VpnServer;JJZZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/VpnState;

    move-result-object v2

    .line 1390
    .end local v2    # "it\\2":Lcom/example/localcast/model/VpnState;
    .end local v16    # "$i$a$-update-LocalCastViewModel$selectVpnServer$1\\2\\1390\\0":I
    nop

    .line 1391
    .local v2, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v15, v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_1

    .line 1392
    nop

    .line 310
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v2    # "nextValue\\1":Ljava/lang/Object;
    .end local v15    # "prevValue\\1":Ljava/lang/Object;
    .end local v18    # "$i$f$update\\1\\309":I
    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnServerLocation:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-virtual/range {p1 .. p1}, Lcom/example/localcast/model/VpnServer;->getFlagEmoji()Ljava/lang/String;

    move-result-object v2

    invoke-virtual/range {p1 .. p1}, Lcom/example/localcast/model/VpnServer;->getCountry()Ljava/lang/String;

    move-result-object v3

    invoke-virtual/range {p1 .. p1}, Lcom/example/localcast/model/VpnServer;->getCity()Ljava/lang/String;

    move-result-object v4

    new-instance v5, Ljava/lang/StringBuilder;

    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v5, " "

    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, " ("

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, ")"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-interface {v1, v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 311
    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lcom/example/localcast/model/VpnState;

    invoke-virtual {v1}, Lcom/example/localcast/model/VpnState;->isConnected()Z

    move-result v1

    if-eqz v1, :cond_0

    .line 312
    move-object v1, v0

    check-cast v1, Landroidx/lifecycle/ViewModel;

    invoke-static {v1}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v2

    new-instance v1, Lcom/example/localcast/viewmodel/LocalCastViewModel$selectVpnServer$2;

    const/4 v3, 0x0

    invoke-direct {v1, v0, v3}, Lcom/example/localcast/viewmodel/LocalCastViewModel$selectVpnServer$2;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v5, v1

    check-cast v5, Lkotlin/jvm/functions/Function2;

    const/4 v6, 0x3

    const/4 v7, 0x0

    const/4 v4, 0x0

    invoke-static/range {v2 .. v7}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 318
    :cond_0
    return-void

    .line 1391
    .restart local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .restart local v2    # "nextValue\\1":Ljava/lang/Object;
    .restart local v15    # "prevValue\\1":Ljava/lang/Object;
    .restart local v18    # "$i$f$update\\1\\309":I
    :cond_1
    move-object/from16 v5, p1

    move/from16 v15, v18

    goto/16 :goto_0
.end method

.method public final sendRemoteCommand(Ljava/lang/String;Lcom/example/localcast/remote/TvRemoteAction;Ljava/lang/String;FFFFLjava/lang/String;)V
    .locals 12
    .param p1, "tvIp"    # Ljava/lang/String;
    .param p2, "action"    # Lcom/example/localcast/remote/TvRemoteAction;
    .param p3, "param"    # Ljava/lang/String;
    .param p4, "dx"    # F
    .param p5, "dy"    # F
    .param p6, "x"    # F
    .param p7, "y"    # F
    .param p8, "text"    # Ljava/lang/String;

    const-string v0, "tvIp"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "action"

    invoke-static {p2, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "param"

    invoke-static {p3, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "text"

    move-object/from16 v8, p8

    invoke-static {v8, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1149
    move-object v0, p1

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v0

    if-nez v0, :cond_0

    move-object v10, p1

    goto :goto_0

    :cond_0
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_targetTvIp:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->isBlank(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_1

    .line 1380
    const/4 v0, 0x0

    .line 1149
    .local v0, "$i$a$-ifBlank-LocalCastViewModel$sendRemoteCommand$target$1\\1\\1149\\0":I
    nop

    .end local v0    # "$i$a$-ifBlank-LocalCastViewModel$sendRemoteCommand$target$1\\1\\1149\\0":I
    const-string v0, "127.0.0.1"

    :cond_1
    check-cast v0, Ljava/lang/String;

    move-object v10, v0

    .line 1150
    .local v10, "target":Ljava/lang/String;
    :goto_0
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v0

    new-instance v1, Lcom/example/localcast/viewmodel/LocalCastViewModel$sendRemoteCommand$1;

    const/4 v11, 0x0

    move-object v9, p0

    move-object v2, p2

    move-object v3, p3

    move/from16 v4, p4

    move/from16 v5, p5

    move/from16 v6, p6

    move/from16 v7, p7

    invoke-direct/range {v1 .. v11}, Lcom/example/localcast/viewmodel/LocalCastViewModel$sendRemoteCommand$1;-><init>(Lcom/example/localcast/remote/TvRemoteAction;Ljava/lang/String;FFFFLjava/lang/String;Lcom/example/localcast/viewmodel/LocalCastViewModel;Ljava/lang/String;Lkotlin/coroutines/Continuation;)V

    move-object v4, v1

    check-cast v4, Lkotlin/jvm/functions/Function2;

    const/4 v5, 0x3

    const/4 v6, 0x0

    const/4 v2, 0x0

    const/4 v3, 0x0

    move-object v1, v0

    invoke-static/range {v1 .. v6}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    .line 1166
    return-void
.end method

.method public final setAppMode(Lcom/example/localcast/model/AppMode;)V
    .locals 1
    .param p1, "mode"    # Lcom/example/localcast/model/AppMode;

    const-string v0, "mode"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 516
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_appMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 517
    return-void
.end method

.method public final setBrowserUrl(Ljava/lang/String;)V
    .locals 7
    .param p1, "url"    # Ljava/lang/String;

    const-string v0, "url"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 275
    move-object v0, p1

    check-cast v0, Ljava/lang/CharSequence;

    invoke-static {v0}, Lkotlin/text/StringsKt;->trim(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v0

    .line 276
    .local v0, "trimmed":Ljava/lang/String;
    nop

    .line 277
    const-string v1, "http://"

    const/4 v2, 0x0

    const/4 v3, 0x2

    const/4 v4, 0x0

    invoke-static {v0, v1, v2, v3, v4}, Lkotlin/text/StringsKt;->startsWith$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_2

    const-string v1, "https://"

    invoke-static {v0, v1, v2, v3, v4}, Lkotlin/text/StringsKt;->startsWith$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_0

    goto :goto_0

    .line 278
    :cond_0
    move-object v5, v0

    check-cast v5, Ljava/lang/CharSequence;

    const-string v6, "."

    check-cast v6, Ljava/lang/CharSequence;

    invoke-static {v5, v6, v2, v3, v4}, Lkotlin/text/StringsKt;->contains$default(Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_1

    move-object v5, v0

    check-cast v5, Ljava/lang/CharSequence;

    const-string v6, " "

    check-cast v6, Ljava/lang/CharSequence;

    invoke-static {v5, v6, v2, v3, v4}, Lkotlin/text/StringsKt;->contains$default(Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z

    move-result v2

    if-nez v2, :cond_1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    goto :goto_1

    .line 279
    :cond_1
    const-string v1, "UTF-8"

    invoke-static {v0, v1}, Ljava/net/URLEncoder;->encode(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "https://www.google.com/search?q="

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    goto :goto_1

    .line 277
    :cond_2
    :goto_0
    move-object v1, v0

    .line 276
    :goto_1
    nop

    .line 281
    .local v1, "formatted":Ljava/lang/String;
    iget-object v2, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_browserUrl:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v2, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 282
    return-void
.end method

.method public final setScreenAwake(Z)V
    .locals 19
    .param p1, "enabled"    # Z

    .line 614
    move-object/from16 v0, p0

    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v2, 0x0

    .line 1441
    .local v2, "$i$f$update\\1\\614":I
    :cond_0
    nop

    .line 1442
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    .line 1443
    .local v3, "prevValue\\1":Ljava/lang/Object;
    move-object v4, v3

    check-cast v4, Lcom/example/localcast/model/ServerInfo;

    .local v4, "it\\2":Lcom/example/localcast/model/ServerInfo;
    const/16 v18, 0x0

    .line 614
    .local v18, "$i$a$-update-LocalCastViewModel$setScreenAwake$1\\2\\1443\\0":I
    const/16 v16, 0x5ff

    const/16 v17, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const/4 v8, 0x0

    const/4 v9, 0x0

    const/4 v10, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const/4 v15, 0x0

    move/from16 v14, p1

    invoke-static/range {v4 .. v17}, Lcom/example/localcast/model/ServerInfo;->copy$default(Lcom/example/localcast/model/ServerInfo;Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/ServerInfo;

    move-result-object v4

    .line 1443
    .end local v4    # "it\\2":Lcom/example/localcast/model/ServerInfo;
    .end local v18    # "$i$a$-update-LocalCastViewModel$setScreenAwake$1\\2\\1443\\0":I
    nop

    .line 1444
    .local v4, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v3, v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_0

    .line 1445
    nop

    .line 615
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v2    # "$i$f$update\\1\\614":I
    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .end local v4    # "nextValue\\1":Ljava/lang/Object;
    return-void
.end method

.method public final setServerPort(I)V
    .locals 19
    .param p1, "newPort"    # I

    .line 604
    move-object/from16 v0, p0

    move/from16 v5, p1

    const/16 v1, 0x400

    const/4 v2, 0x0

    if-gt v1, v5, :cond_0

    const/high16 v1, 0x10000

    if-ge v5, v1, :cond_0

    const/4 v2, 0x1

    :cond_0
    if-eqz v2, :cond_2

    .line 605
    iget-object v15, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v15, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/16 v16, 0x0

    .line 1436
    .local v16, "$i$f$update\\1\\605":I
    :goto_0
    nop

    .line 1437
    invoke-interface {v15}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    .line 1438
    .local v1, "prevValue\\1":Ljava/lang/Object;
    move-object v2, v1

    .end local v1    # "prevValue\\1":Ljava/lang/Object;
    .local v2, "prevValue\\1":Ljava/lang/Object;
    move-object v1, v2

    check-cast v1, Lcom/example/localcast/model/ServerInfo;

    .local v1, "it\\2":Lcom/example/localcast/model/ServerInfo;
    const/16 v17, 0x0

    .line 605
    .local v17, "$i$a$-update-LocalCastViewModel$setServerPort$1\\2\\1438\\0":I
    const/16 v13, 0x7f7

    const/4 v14, 0x0

    move-object v3, v2

    .end local v2    # "prevValue\\1":Ljava/lang/Object;
    .local v3, "prevValue\\1":Ljava/lang/Object;
    const/4 v2, 0x0

    move-object v4, v3

    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .local v4, "prevValue\\1":Ljava/lang/Object;
    const/4 v3, 0x0

    move-object v6, v4

    .end local v4    # "prevValue\\1":Ljava/lang/Object;
    .local v6, "prevValue\\1":Ljava/lang/Object;
    const/4 v4, 0x0

    move-object v7, v6

    .end local v6    # "prevValue\\1":Ljava/lang/Object;
    .local v7, "prevValue\\1":Ljava/lang/Object;
    const/4 v6, 0x0

    move-object v8, v7

    .end local v7    # "prevValue\\1":Ljava/lang/Object;
    .local v8, "prevValue\\1":Ljava/lang/Object;
    const/4 v7, 0x0

    move-object v9, v8

    .end local v8    # "prevValue\\1":Ljava/lang/Object;
    .local v9, "prevValue\\1":Ljava/lang/Object;
    const/4 v8, 0x0

    move-object v10, v9

    .end local v9    # "prevValue\\1":Ljava/lang/Object;
    .local v10, "prevValue\\1":Ljava/lang/Object;
    const/4 v9, 0x0

    move-object v11, v10

    .end local v10    # "prevValue\\1":Ljava/lang/Object;
    .local v11, "prevValue\\1":Ljava/lang/Object;
    const/4 v10, 0x0

    move-object v12, v11

    .end local v11    # "prevValue\\1":Ljava/lang/Object;
    .local v12, "prevValue\\1":Ljava/lang/Object;
    const/4 v11, 0x0

    move-object/from16 v18, v12

    .end local v12    # "prevValue\\1":Ljava/lang/Object;
    .local v18, "prevValue\\1":Ljava/lang/Object;
    const/4 v12, 0x0

    move-object/from16 v0, v18

    .end local v18    # "prevValue\\1":Ljava/lang/Object;
    .local v0, "prevValue\\1":Ljava/lang/Object;
    invoke-static/range {v1 .. v14}, Lcom/example/localcast/model/ServerInfo;->copy$default(Lcom/example/localcast/model/ServerInfo;Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/ServerInfo;

    move-result-object v1

    .line 1438
    .end local v1    # "it\\2":Lcom/example/localcast/model/ServerInfo;
    .end local v17    # "$i$a$-update-LocalCastViewModel$setServerPort$1\\2\\1438\\0":I
    nop

    .line 1439
    .local v1, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v15, v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_1

    .line 1440
    nop

    .line 606
    .end local v0    # "prevValue\\1":Ljava/lang/Object;
    .end local v1    # "nextValue\\1":Ljava/lang/Object;
    .end local v15    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v16    # "$i$f$update\\1\\605":I
    move-object/from16 v2, p0

    iget-object v0, v2, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {v0}, Lcom/example/localcast/network/LocalNanoHttpServer;->isRunning()Z

    move-result v0

    if-eqz v0, :cond_3

    .line 607
    invoke-virtual {v2}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->stopSharing()V

    .line 608
    invoke-virtual {v2}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->startSharing()V

    goto :goto_1

    .line 1439
    .restart local v0    # "prevValue\\1":Ljava/lang/Object;
    .restart local v1    # "nextValue\\1":Ljava/lang/Object;
    .restart local v15    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .restart local v16    # "$i$f$update\\1\\605":I
    :cond_1
    move-object/from16 v2, p0

    move/from16 v5, p1

    move-object v0, v2

    goto :goto_0

    .line 604
    .end local v0    # "prevValue\\1":Ljava/lang/Object;
    .end local v1    # "nextValue\\1":Ljava/lang/Object;
    .end local v15    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v16    # "$i$f$update\\1\\605":I
    :cond_2
    move-object v2, v0

    .line 611
    :cond_3
    :goto_1
    return-void
.end method

.method public final setTargetTvIp(Ljava/lang/String;)V
    .locals 2
    .param p1, "ip"    # Ljava/lang/String;

    const-string v0, "ip"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1136
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_targetTvIp:Lkotlinx/coroutines/flow/MutableStateFlow;

    move-object v1, p1

    check-cast v1, Ljava/lang/CharSequence;

    invoke-static {v1}, Lkotlin/text/StringsKt;->trim(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 1137
    return-void
.end method

.method public final setTvBufferAheadMode(Ljava/lang/String;)V
    .locals 1
    .param p1, "mode"    # Ljava/lang/String;

    const-string v0, "mode"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 404
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvBufferAheadMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 405
    return-void
.end method

.method public final setTvHost(Ljava/lang/String;)V
    .locals 2
    .param p1, "host"    # Ljava/lang/String;

    const-string v0, "host"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 878
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvHost:Lkotlinx/coroutines/flow/MutableStateFlow;

    move-object v1, p1

    check-cast v1, Ljava/lang/CharSequence;

    invoke-static {v1}, Lkotlin/text/StringsKt;->trim(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 879
    return-void
.end method

.method public final setVpnServerLocation(Ljava/lang/String;)V
    .locals 9
    .param p1, "location"    # Ljava/lang/String;

    const-string v0, "location"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 301
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnServerLocation:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0, p1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 302
    invoke-static {}, Lcom/example/localcast/model/BrowserModelsKt;->getDefaultVpnServers()Ljava/util/List;

    move-result-object v0

    check-cast v0, Ljava/lang/Iterable;

    .local v0, "$this$firstOrNull\\1":Ljava/lang/Iterable;
    const/4 v1, 0x0

    .line 1386
    .local v1, "$i$f$firstOrNull\\1\\302":I
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :cond_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_3

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    .local v3, "element\\1":Ljava/lang/Object;
    move-object v4, v3

    check-cast v4, Lcom/example/localcast/model/VpnServer;

    .local v4, "it\\2":Lcom/example/localcast/model/VpnServer;
    const/4 v5, 0x0

    .line 302
    .local v5, "$i$a$-firstOrNull-LocalCastViewModel$setVpnServerLocation$match$1\\2\\1386\\0":I
    invoke-virtual {v4}, Lcom/example/localcast/model/VpnServer;->getCity()Ljava/lang/String;

    move-result-object v6

    check-cast v6, Ljava/lang/CharSequence;

    move-object v7, p1

    check-cast v7, Ljava/lang/CharSequence;

    const/4 v8, 0x1

    invoke-static {v6, v7, v8}, Lkotlin/text/StringsKt;->contains(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    move-result v6

    if-nez v6, :cond_2

    invoke-virtual {v4}, Lcom/example/localcast/model/VpnServer;->getCountry()Ljava/lang/String;

    move-result-object v6

    check-cast v6, Ljava/lang/CharSequence;

    move-object v7, p1

    check-cast v7, Ljava/lang/CharSequence;

    invoke-static {v6, v7, v8}, Lkotlin/text/StringsKt;->contains(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    move-result v6

    if-eqz v6, :cond_1

    goto :goto_0

    :cond_1
    const/4 v8, 0x0

    .line 1386
    .end local v4    # "it\\2":Lcom/example/localcast/model/VpnServer;
    .end local v5    # "$i$a$-firstOrNull-LocalCastViewModel$setVpnServerLocation$match$1\\2\\1386\\0":I
    :cond_2
    :goto_0
    if-eqz v8, :cond_0

    goto :goto_1

    .line 1387
    .end local v3    # "element\\1":Ljava/lang/Object;
    :cond_3
    const/4 v3, 0x0

    .line 302
    .end local v0    # "$this$firstOrNull\\1":Ljava/lang/Iterable;
    .end local v1    # "$i$f$firstOrNull\\1\\302":I
    :goto_1
    move-object v0, v3

    check-cast v0, Lcom/example/localcast/model/VpnServer;

    .line 303
    .local v0, "match":Lcom/example/localcast/model/VpnServer;
    if-eqz v0, :cond_4

    .line 304
    invoke-virtual {p0, v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->selectVpnServer(Lcom/example/localcast/model/VpnServer;)V

    .line 306
    :cond_4
    return-void
.end method

.method public final showDeviceSetupScreen()V
    .locals 2

    .line 508
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDeviceSetupScreenVisible:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 509
    return-void
.end method

.method public final startSharing()V
    .locals 35

    .line 555
    :try_start_0
    move-object/from16 v0, p0

    sget-object v1, Lcom/example/localcast/network/LocalNetworkManager;->INSTANCE:Lcom/example/localcast/network/LocalNetworkManager;

    invoke-virtual {v1}, Lcom/example/localcast/network/LocalNetworkManager;->getPrimaryIpAddress()Ljava/lang/String;

    move-result-object v5

    .line 556
    .local v5, "primaryIp":Ljava/lang/String;
    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {v1}, Lcom/example/localcast/network/LocalNanoHttpServer;->startSafe()Z

    move-result v1

    .line 557
    .local v1, "success":Z
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {v2}, Lcom/example/localcast/network/LocalNanoHttpServer;->getPairingPin()Ljava/lang/String;

    move-result-object v7

    .line 558
    .local v7, "pin":Ljava/lang/String;
    if-eqz v1, :cond_1

    .line 559
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v2, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/16 v16, 0x0

    .line 1416
    .local v16, "$i$f$update\\1\\559":I
    :goto_0
    nop

    .line 1417
    invoke-interface {v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    .line 1418
    .local v3, "prevValue\\1":Ljava/lang/Object;
    move-object v4, v2

    .end local v2    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v4, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    move-object v2, v3

    check-cast v2, Lcom/example/localcast/model/ServerInfo;

    .local v2, "it\\2":Lcom/example/localcast/model/ServerInfo;
    const/16 v17, 0x0

    .line 560
    .local v17, "$i$a$-update-LocalCastViewModel$startSharing$1\\2\\1418\\0":I
    nop

    .line 561
    move-object v6, v3

    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .local v6, "prevValue\\1":Ljava/lang/Object;
    sget-object v3, Lcom/example/localcast/model/ServerStatus;->SHARING:Lcom/example/localcast/model/ServerStatus;

    .line 560
    nop

    .line 562
    nop

    .line 560
    nop

    .line 563
    nop

    .line 560
    nop

    .line 564
    iget-object v8, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v8}, Lcom/example/localcast/storage/MediaRepository;->getMediaItems()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v8

    invoke-interface {v8}, Lkotlinx/coroutines/flow/StateFlow;->getValue()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/util/List;

    invoke-interface {v8}, Ljava/util/List;->size()I

    move-result v9

    .line 560
    const/16 v14, 0x7aa

    const/4 v15, 0x0

    move-object v8, v4

    .end local v4    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v8, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v4, 0x0

    move-object v10, v6

    .end local v6    # "prevValue\\1":Ljava/lang/Object;
    .local v10, "prevValue\\1":Ljava/lang/Object;
    const/4 v6, 0x0

    move-object v11, v8

    .end local v8    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v11, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v8, 0x0

    move-object v12, v10

    .end local v10    # "prevValue\\1":Ljava/lang/Object;
    .local v12, "prevValue\\1":Ljava/lang/Object;
    const/4 v10, 0x0

    move-object v13, v11

    .end local v11    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v13, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v11, 0x0

    move-object/from16 v18, v12

    .end local v12    # "prevValue\\1":Ljava/lang/Object;
    .local v18, "prevValue\\1":Ljava/lang/Object;
    const/4 v12, 0x0

    move-object/from16 v19, v13

    .end local v13    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v19, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v13, 0x0

    move/from16 v20, v1

    move-object/from16 v0, v18

    move-object/from16 v1, v19

    .end local v18    # "prevValue\\1":Ljava/lang/Object;
    .end local v19    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v0, "prevValue\\1":Ljava/lang/Object;
    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .local v20, "success":Z
    invoke-static/range {v2 .. v15}, Lcom/example/localcast/model/ServerInfo;->copy$default(Lcom/example/localcast/model/ServerInfo;Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/ServerInfo;

    move-result-object v3

    .line 565
    nop

    .line 1418
    .end local v2    # "it\\2":Lcom/example/localcast/model/ServerInfo;
    .end local v17    # "$i$a$-update-LocalCastViewModel$startSharing$1\\2\\1418\\0":I
    nop

    .line 1419
    .local v3, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v0, v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_0

    .line 1420
    move-object/from16 v0, p0

    .end local v0    # "prevValue\\1":Ljava/lang/Object;
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v3    # "nextValue\\1":Ljava/lang/Object;
    .end local v16    # "$i$f$update\\1\\559":I
    goto :goto_1

    .line 1419
    .restart local v0    # "prevValue\\1":Ljava/lang/Object;
    .restart local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .restart local v3    # "nextValue\\1":Ljava/lang/Object;
    .restart local v16    # "$i$f$update\\1\\559":I
    :cond_0
    move-object/from16 v0, p0

    move-object v2, v1

    move/from16 v1, v20

    goto :goto_0

    .line 568
    .end local v0    # "prevValue\\1":Ljava/lang/Object;
    .end local v3    # "nextValue\\1":Ljava/lang/Object;
    .end local v16    # "$i$f$update\\1\\559":I
    .end local v20    # "success":Z
    .local v1, "success":Z
    :cond_1
    move/from16 v20, v1

    .end local v1    # "success":Z
    .restart local v20    # "success":Z
    move-object/from16 v0, p0

    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v2, 0x0

    .line 1421
    .local v2, "$i$f$update\\3\\568":I
    :cond_2
    nop

    .line 1422
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    .line 1423
    .local v3, "prevValue\\3":Ljava/lang/Object;
    move-object/from16 v21, v3

    check-cast v21, Lcom/example/localcast/model/ServerInfo;

    .local v21, "it\\4":Lcom/example/localcast/model/ServerInfo;
    const/4 v4, 0x0

    .line 569
    .local v4, "$i$a$-update-LocalCastViewModel$startSharing$2\\4\\1423\\0":I
    nop

    .line 570
    sget-object v22, Lcom/example/localcast/model/ServerStatus;->ERROR:Lcom/example/localcast/model/ServerStatus;

    .line 569
    nop

    .line 571
    iget-object v6, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {v6}, Lcom/example/localcast/network/LocalNanoHttpServer;->getPort()I

    move-result v6

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    const-string v9, "Could not bind to port "

    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v6

    const-string v8, ". Check if port is in use."

    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v32

    .line 569
    const/16 v33, 0x3fe

    const/16 v34, 0x0

    const/16 v23, 0x0

    const/16 v24, 0x0

    const/16 v25, 0x0

    const/16 v26, 0x0

    const/16 v27, 0x0

    const/16 v28, 0x0

    const/16 v29, 0x0

    const/16 v30, 0x0

    const/16 v31, 0x0

    invoke-static/range {v21 .. v34}, Lcom/example/localcast/model/ServerInfo;->copy$default(Lcom/example/localcast/model/ServerInfo;Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/ServerInfo;

    move-result-object v6

    .line 572
    nop

    .line 1423
    .end local v4    # "$i$a$-update-LocalCastViewModel$startSharing$2\\4\\1423\\0":I
    .end local v21    # "it\\4":Lcom/example/localcast/model/ServerInfo;
    nop

    .line 1424
    .local v6, "nextValue\\3":Ljava/lang/Object;
    invoke-interface {v1, v3, v6}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_2

    .line 1425
    nop

    .line 575
    .end local v1    # "$this$update\\3":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v2    # "$i$f$update\\3\\568":I
    .end local v3    # "prevValue\\3":Ljava/lang/Object;
    .end local v6    # "nextValue\\3":Ljava/lang/Object;
    :goto_1
    invoke-virtual {v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->runDiagnostics()V
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    return-void

    :catch_0
    move-exception v1

    const-string v2, "LocalCastVM"

    const-string v3, "Safe catch: startSharing error"

    invoke-static {v2, v3, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    return-void
.end method

.method public final startTvBackgroundService(Landroid/content/Context;)V
    .locals 3
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1317
    :try_start_0
    sget-object v0, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->INSTANCE:Lcom/example/localcast/remote/TvBackgroundPermissionManager;

    invoke-virtual {v0, p1}, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->startTvBackgroundService(Landroid/content/Context;)V

    .line 1318
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    const-string v1, "TvBackground"

    const-string v2, "Ignored background service start failure"

    invoke-static {v1, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 1319
    :goto_0
    return-void
.end method

.method public final stopSharing()V
    .locals 19

    .line 579
    move-object/from16 v0, p0

    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {v1}, Lcom/example/localcast/network/LocalNanoHttpServer;->stopSafe()V

    .line 580
    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_serverInfo:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v2, 0x0

    .line 1426
    .local v2, "$i$f$update\\1\\580":I
    :cond_0
    nop

    .line 1427
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    .line 1428
    .local v3, "prevValue\\1":Ljava/lang/Object;
    move-object v4, v3

    check-cast v4, Lcom/example/localcast/model/ServerInfo;

    .local v4, "it\\2":Lcom/example/localcast/model/ServerInfo;
    const/16 v18, 0x0

    .line 581
    .local v18, "$i$a$-update-LocalCastViewModel$stopSharing$1\\2\\1428\\0":I
    nop

    .line 582
    sget-object v5, Lcom/example/localcast/model/ServerStatus;->OFFLINE:Lcom/example/localcast/model/ServerStatus;

    .line 581
    nop

    .line 583
    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v12

    .line 581
    const/16 v16, 0x77e

    const/16 v17, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const/4 v8, 0x0

    const/4 v9, 0x0

    const/4 v10, 0x0

    const/4 v11, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    const/4 v15, 0x0

    invoke-static/range {v4 .. v17}, Lcom/example/localcast/model/ServerInfo;->copy$default(Lcom/example/localcast/model/ServerInfo;Lcom/example/localcast/model/ServerStatus;Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;ZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/ServerInfo;

    move-result-object v5

    .line 584
    nop

    .line 1428
    .end local v4    # "it\\2":Lcom/example/localcast/model/ServerInfo;
    .end local v18    # "$i$a$-update-LocalCastViewModel$stopSharing$1\\2\\1428\\0":I
    nop

    .line 1429
    .local v5, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v3, v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v4

    if-eqz v4, :cond_0

    .line 1430
    nop

    .line 586
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v2    # "$i$f$update\\1\\580":I
    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .end local v5    # "nextValue\\1":Ljava/lang/Object;
    invoke-virtual {v0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->runDiagnostics()V

    .line 587
    return-void
.end method

.method public final stopTvBackgroundService(Landroid/content/Context;)V
    .locals 2
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1322
    sget-object v0, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->INSTANCE:Lcom/example/localcast/remote/TvBackgroundPermissionManager;

    invoke-virtual {v0, p1}, Lcom/example/localcast/remote/TvBackgroundPermissionManager;->stopTvBackgroundService(Landroid/content/Context;)V

    .line 1323
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isTvBackgroundServiceRunning:Lkotlinx/coroutines/flow/MutableStateFlow;

    const/4 v1, 0x0

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 1324
    return-void
.end method

.method public final toggleDesktopMode()V
    .locals 2

    .line 400
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDesktopMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isDesktopMode:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    xor-int/lit8 v1, v1, 0x1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 401
    return-void
.end method

.method public final toggleFolderAuthorization(Ljava/lang/String;)V
    .locals 2
    .param p1, "folderId"    # Ljava/lang/String;

    const-string v0, "folderId"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 596
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v0, p1}, Lcom/example/localcast/storage/MediaRepository;->toggleFolderAuthorization(Ljava/lang/String;)V

    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->repository:Lcom/example/localcast/storage/MediaRepository;

    invoke-virtual {v0}, Lcom/example/localcast/storage/MediaRepository;->getMediaItems()Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v0

    invoke-interface {v0}, Lkotlinx/coroutines/flow/StateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/List;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->server:Lcom/example/localcast/network/LocalNanoHttpServer;

    invoke-virtual {v1, v0}, Lcom/example/localcast/network/LocalNanoHttpServer;->updateAuthorizedItems(Ljava/util/List;)V

    .line 597
    return-void
.end method

.method public final toggleMusicPlayPause()V
    .locals 3

    .line 626
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPlayingMusic:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPlayingMusic:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    const/4 v2, 0x1

    xor-int/2addr v1, v2

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 627
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPlayingMusic:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Boolean;

    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    if-eqz v0, :cond_0

    invoke-direct {p0}, Lcom/example/localcast/viewmodel/LocalCastViewModel;->startMusicTimer()V

    goto :goto_0

    :cond_0
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->musicJob:Lkotlinx/coroutines/Job;

    if-eqz v0, :cond_1

    const/4 v1, 0x0

    invoke-static {v0, v1, v2, v1}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 628
    :cond_1
    :goto_0
    return-void
.end method

.method public final togglePhotoSlideshow(I)V
    .locals 10
    .param p1, "total"    # I

    .line 694
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPhotoSlideshowActive:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPhotoSlideshowActive:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    const/4 v2, 0x1

    xor-int/2addr v1, v2

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 695
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isPhotoSlideshowActive:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Boolean;

    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v0

    .line 704
    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->slideshowJob:Lkotlinx/coroutines/Job;

    .line 695
    const/4 v3, 0x0

    if-eqz v0, :cond_1

    .line 696
    if-eqz v1, :cond_0

    invoke-static {v1, v3, v2, v3}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 697
    :cond_0
    move-object v0, p0

    check-cast v0, Landroidx/lifecycle/ViewModel;

    invoke-static {v0}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v4

    new-instance v0, Lcom/example/localcast/viewmodel/LocalCastViewModel$togglePhotoSlideshow$1;

    invoke-direct {v0, p0, p1, v3}, Lcom/example/localcast/viewmodel/LocalCastViewModel$togglePhotoSlideshow$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;ILkotlin/coroutines/Continuation;)V

    move-object v7, v0

    check-cast v7, Lkotlin/jvm/functions/Function2;

    const/4 v8, 0x3

    const/4 v9, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    invoke-static/range {v4 .. v9}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->slideshowJob:Lkotlinx/coroutines/Job;

    goto :goto_0

    .line 704
    :cond_1
    if-eqz v1, :cond_2

    invoke-static {v1, v3, v2, v3}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 706
    :cond_2
    :goto_0
    return-void
.end method

.method public final toggleTvAudioBoost()V
    .locals 2

    .line 236
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvAudioBoost:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvAudioBoost:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    xor-int/lit8 v1, v1, 0x1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 237
    return-void
.end method

.method public final toggleTvKeepScreenOn()V
    .locals 2

    .line 240
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvKeepScreenOn:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvKeepScreenOn:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    xor-int/lit8 v1, v1, 0x1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 241
    return-void
.end method

.method public final toggleTvOverscanPadding()V
    .locals 2

    .line 232
    iget-object v0, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvOverscanPadding:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v1, p0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_tvOverscanPadding:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    xor-int/lit8 v1, v1, 0x1

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 233
    return-void
.end method

.method public final toggleVpnAdBlocker()V
    .locals 18

    .line 325
    move-object/from16 v0, p0

    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v2, 0x0

    .line 1398
    .local v2, "$i$f$update\\1\\325":I
    :cond_0
    nop

    .line 1399
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    .line 1400
    .local v3, "prevValue\\1":Ljava/lang/Object;
    move-object v4, v3

    check-cast v4, Lcom/example/localcast/model/VpnState;

    .local v4, "it\\2":Lcom/example/localcast/model/VpnState;
    const/16 v17, 0x0

    .line 325
    .local v17, "$i$a$-update-LocalCastViewModel$toggleVpnAdBlocker$1\\2\\1400\\0":I
    invoke-virtual {v4}, Lcom/example/localcast/model/VpnState;->getAdBlockerEnabled()Z

    move-result v5

    xor-int/lit8 v13, v5, 0x1

    const/16 v15, 0xbf

    const/16 v16, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const-wide/16 v8, 0x0

    const-wide/16 v10, 0x0

    const/4 v12, 0x0

    const/4 v14, 0x0

    invoke-static/range {v4 .. v16}, Lcom/example/localcast/model/VpnState;->copy$default(Lcom/example/localcast/model/VpnState;ZZLcom/example/localcast/model/VpnServer;JJZZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/VpnState;

    move-result-object v4

    .line 1400
    .end local v4    # "it\\2":Lcom/example/localcast/model/VpnState;
    .end local v17    # "$i$a$-update-LocalCastViewModel$toggleVpnAdBlocker$1\\2\\1400\\0":I
    nop

    .line 1401
    .local v4, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v3, v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_0

    .line 1402
    nop

    .line 326
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v2    # "$i$f$update\\1\\325":I
    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .end local v4    # "nextValue\\1":Ljava/lang/Object;
    return-void
.end method

.method public final toggleVpnKillSwitch()V
    .locals 18

    .line 321
    move-object/from16 v0, p0

    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v2, 0x0

    .line 1393
    .local v2, "$i$f$update\\1\\321":I
    :cond_0
    nop

    .line 1394
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    .line 1395
    .local v3, "prevValue\\1":Ljava/lang/Object;
    move-object v4, v3

    check-cast v4, Lcom/example/localcast/model/VpnState;

    .local v4, "it\\2":Lcom/example/localcast/model/VpnState;
    const/16 v17, 0x0

    .line 321
    .local v17, "$i$a$-update-LocalCastViewModel$toggleVpnKillSwitch$1\\2\\1395\\0":I
    invoke-virtual {v4}, Lcom/example/localcast/model/VpnState;->getKillSwitchEnabled()Z

    move-result v5

    xor-int/lit8 v12, v5, 0x1

    const/16 v15, 0xdf

    const/16 v16, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const-wide/16 v8, 0x0

    const-wide/16 v10, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    invoke-static/range {v4 .. v16}, Lcom/example/localcast/model/VpnState;->copy$default(Lcom/example/localcast/model/VpnState;ZZLcom/example/localcast/model/VpnServer;JJZZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/VpnState;

    move-result-object v4

    .line 1395
    .end local v4    # "it\\2":Lcom/example/localcast/model/VpnState;
    .end local v17    # "$i$a$-update-LocalCastViewModel$toggleVpnKillSwitch$1\\2\\1395\\0":I
    nop

    .line 1396
    .local v4, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v3, v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_0

    .line 1397
    nop

    .line 322
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v2    # "$i$f$update\\1\\321":I
    .end local v3    # "prevValue\\1":Ljava/lang/Object;
    .end local v4    # "nextValue\\1":Ljava/lang/Object;
    return-void
.end method

.method public final toggleVpnShield(Ljava/lang/Boolean;)V
    .locals 19
    .param p1, "enabled"    # Ljava/lang/Boolean;

    .line 285
    move-object/from16 v0, p0

    const/4 v1, 0x1

    if-eqz p1, :cond_0

    invoke-virtual/range {p1 .. p1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v2

    goto :goto_0

    :cond_0
    iget-object v2, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lcom/example/localcast/model/VpnState;

    invoke-virtual {v2}, Lcom/example/localcast/model/VpnState;->isConnected()Z

    move-result v2

    if-nez v2, :cond_1

    move v2, v1

    goto :goto_0

    :cond_1
    const/4 v2, 0x0

    .line 286
    .local v2, "newState":Z
    :goto_0
    iget-object v3, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_isVpnShieldEnabled:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v4

    invoke-interface {v3, v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 287
    const/4 v3, 0x0

    if-eqz v2, :cond_2

    .line 288
    move-object v1, v0

    check-cast v1, Landroidx/lifecycle/ViewModel;

    invoke-static {v1}, Landroidx/lifecycle/ViewModelKt;->getViewModelScope(Landroidx/lifecycle/ViewModel;)Lkotlinx/coroutines/CoroutineScope;

    move-result-object v4

    new-instance v1, Lcom/example/localcast/viewmodel/LocalCastViewModel$toggleVpnShield$1;

    invoke-direct {v1, v0, v3}, Lcom/example/localcast/viewmodel/LocalCastViewModel$toggleVpnShield$1;-><init>(Lcom/example/localcast/viewmodel/LocalCastViewModel;Lkotlin/coroutines/Continuation;)V

    move-object v7, v1

    check-cast v7, Lkotlin/jvm/functions/Function2;

    const/4 v8, 0x3

    const/4 v9, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    invoke-static/range {v4 .. v9}, Lkotlinx/coroutines/BuildersKt;->launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;

    goto :goto_1

    .line 295
    :cond_2
    iget-object v4, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->vpnJob:Lkotlinx/coroutines/Job;

    if-eqz v4, :cond_3

    invoke-static {v4, v3, v1, v3}, Lkotlinx/coroutines/Job$DefaultImpls;->cancel$default(Lkotlinx/coroutines/Job;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V

    .line 296
    :cond_3
    iget-object v1, v0, Lcom/example/localcast/viewmodel/LocalCastViewModel;->_vpnState:Lkotlinx/coroutines/flow/MutableStateFlow;

    .local v1, "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    const/4 v3, 0x0

    .line 1381
    .local v3, "$i$f$update\\1\\296":I
    :cond_4
    nop

    .line 1382
    invoke-interface {v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v4

    .line 1383
    .local v4, "prevValue\\1":Ljava/lang/Object;
    move-object v5, v4

    check-cast v5, Lcom/example/localcast/model/VpnState;

    .local v5, "it\\2":Lcom/example/localcast/model/VpnState;
    const/16 v18, 0x0

    .line 296
    .local v18, "$i$a$-update-LocalCastViewModel$toggleVpnShield$2\\2\\1383\\0":I
    const/16 v16, 0xfc

    const/16 v17, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const/4 v8, 0x0

    const-wide/16 v9, 0x0

    const-wide/16 v11, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    const/4 v15, 0x0

    invoke-static/range {v5 .. v17}, Lcom/example/localcast/model/VpnState;->copy$default(Lcom/example/localcast/model/VpnState;ZZLcom/example/localcast/model/VpnServer;JJZZLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/VpnState;

    move-result-object v5

    .line 1383
    .end local v5    # "it\\2":Lcom/example/localcast/model/VpnState;
    .end local v18    # "$i$a$-update-LocalCastViewModel$toggleVpnShield$2\\2\\1383\\0":I
    nop

    .line 1384
    .local v5, "nextValue\\1":Ljava/lang/Object;
    invoke-interface {v1, v4, v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->compareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_4

    .line 1385
    nop

    .line 298
    .end local v1    # "$this$update\\1":Lkotlinx/coroutines/flow/MutableStateFlow;
    .end local v3    # "$i$f$update\\1\\296":I
    .end local v4    # "prevValue\\1":Ljava/lang/Object;
    .end local v5    # "nextValue\\1":Ljava/lang/Object;
    :goto_1
    return-void
.end method
