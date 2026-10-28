.class public final Lcom/example/localcast/storage/MediaRepository;
.super Ljava/lang/Object;
.source "MediaRepository.kt"


# annotations
.annotation system Ldalvik/annotation/SourceDebugExtension;
    value = "SMAP\nMediaRepository.kt\nKotlin\n*S Kotlin\n*F\n+ 1 MediaRepository.kt\ncom/example/localcast/storage/MediaRepository\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,406:1\n774#2:407\n865#2,2:408\n1563#2:410\n1634#2,3:411\n774#2:414\n865#2,2:415\n1563#2:417\n1634#2,3:418\n1563#2:421\n1634#2,3:422\n1563#2:425\n1634#2,3:426\n774#2:429\n865#2,2:430\n774#2:433\n865#2,2:434\n2746#2,3:436\n1#3:432\n*S KotlinDebug\n*F\n+ 1 MediaRepository.kt\ncom/example/localcast/storage/MediaRepository\n*L\n252#1:407\n252#1:408,2\n256#1:410\n256#1:411,3\n273#1:414\n273#1:415,2\n277#1:417\n277#1:418,3\n291#1:421\n291#1:422,3\n305#1:425\n305#1:426,3\n328#1:429\n328#1:430,2\n342#1:433\n342#1:434,2\n378#1:436,3\n*E\n"
.end annotation

.annotation runtime Lkotlin/Metadata;
    d1 = {
        "\u0000x\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0008\u0006\n\u0002\u0018\u0002\n\u0002\u0008\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0008\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\u0008\u0002\n\u0002\u0010\t\n\u0002\u0008\u0012\n\u0002\u0018\u0002\n\u0002\u0008\u0006\n\u0002\u0010!\n\u0002\u0008\u0003\u0008\u0007\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0004\u0008\u0004\u0010\u0005J\u0014\u0010\"\u001a\u0008\u0012\u0004\u0012\u00020\u000f0\u0008H\u0086@\u00a2\u0006\u0002\u0010#J0\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020\'2\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020)2\u0006\u0010+\u001a\u00020,2\u0008\u0008\u0002\u0010-\u001a\u00020,J\u000e\u0010.\u001a\u00020%2\u0006\u0010/\u001a\u00020)J\u0016\u00100\u001a\u00020%2\u0006\u0010&\u001a\u00020\'2\u0006\u00101\u001a\u00020)J\u000e\u00102\u001a\u00020%2\u0006\u00103\u001a\u00020\u0013J(\u00104\u001a\u00020%2\u0006\u00105\u001a\u00020)2\u0006\u00106\u001a\u00020,2\u0006\u00107\u001a\u00020,2\u0008\u0008\u0002\u00108\u001a\u00020,J\u0016\u00109\u001a\u00020%2\u0006\u00105\u001a\u00020)2\u0006\u0010:\u001a\u00020,J\u0016\u0010;\u001a\u00020%2\u0006\u00105\u001a\u00020)2\u0006\u0010<\u001a\u00020)J\u0016\u0010=\u001a\u00020%2\u0006\u0010>\u001a\u00020?2\u0006\u0010@\u001a\u00020\u000fJ\u000e\u0010A\u001a\u00020%2\u0006\u00105\u001a\u00020)J\u000c\u0010B\u001a\u0008\u0012\u0004\u0012\u00020\u000f0\u0008J\u001e\u0010C\u001a\u00020%2\u0006\u0010D\u001a\u00020?2\u000c\u0010E\u001a\u0008\u0012\u0004\u0012\u00020\u000f0FH\u0002J\u0010\u0010G\u001a\u00020)2\u0006\u0010H\u001a\u00020)H\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\t0\u00080\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\n\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\t0\u00080\u000b\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u000c\u0010\rR\u001a\u0010\u000e\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\u000f0\u00080\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\u0010\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\u000f0\u00080\u000b\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u0011\u0010\rR\u001a\u0010\u0012\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\u00130\u00080\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\u0014\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\u00130\u00080\u000b\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u0015\u0010\rR\u001a\u0010\u0016\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\u000f0\u00080\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\u0017\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\u000f0\u00080\u000b\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u0018\u0010\rR\u0011\u0010\u0019\u001a\u00020\u001a\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008\u001b\u0010\u001cR\u001d\u0010\u001d\u001a\u000e\u0012\n\u0012\u0008\u0012\u0004\u0012\u00020\u001f0\u00080\u001e\u00a2\u0006\u0008\n\u0000\u001a\u0004\u0008 \u0010!\u00a8\u0006I"
    }
    d2 = {
        "Lcom/example/localcast/storage/MediaRepository;",
        "",
        "context",
        "Landroid/content/Context;",
        "<init>",
        "(Landroid/content/Context;)V",
        "_authorizedFolders",
        "Lkotlinx/coroutines/flow/MutableStateFlow;",
        "",
        "Lcom/example/localcast/model/MediaFolder;",
        "authorizedFolders",
        "Lkotlinx/coroutines/flow/StateFlow;",
        "getAuthorizedFolders",
        "()Lkotlinx/coroutines/flow/StateFlow;",
        "_mediaItems",
        "Lcom/example/localcast/model/MediaItem;",
        "mediaItems",
        "getMediaItems",
        "_transfers",
        "Lcom/example/localcast/model/TransferItem;",
        "transfers",
        "getTransfers",
        "_tvDownloads",
        "tvDownloads",
        "getTvDownloads",
        "videoScanner",
        "Lcom/example/localcast/storage/VideoFileScannerService;",
        "getVideoScanner",
        "()Lcom/example/localcast/storage/VideoFileScannerService;",
        "indexedVideosFlow",
        "Lkotlinx/coroutines/flow/Flow;",
        "Lcom/example/localcast/storage/db/VideoEntity;",
        "getIndexedVideosFlow",
        "()Lkotlinx/coroutines/flow/Flow;",
        "queryDeviceMediaStore",
        "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;",
        "addPickedMedia",
        "",
        "uri",
        "Landroid/net/Uri;",
        "mimeType",
        "",
        "name",
        "sizeBytes",
        "",
        "durationMs",
        "toggleFolderAuthorization",
        "folderId",
        "addSafAuthorizedFolder",
        "folderName",
        "addTransfer",
        "item",
        "updateTransferProgress",
        "id",
        "transferred",
        "speed",
        "total",
        "completeTransfer",
        "finalSize",
        "failTransfer",
        "errorMessage",
        "addTvDownloadedFile",
        "file",
        "Ljava/io/File;",
        "originalItem",
        "deleteTvDownloadedFile",
        "loadTvDownloadedFiles",
        "scanDirectoryForVideos",
        "dir",
        "list",
        "",
        "guessMimeType",
        "filename",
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
.field private final _authorizedFolders:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaFolder;",
            ">;>;"
        }
    .end annotation
.end field

.field private final _mediaItems:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
        }
    .end annotation
.end field

.field private final _transfers:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/TransferItem;",
            ">;>;"
        }
    .end annotation
.end field

.field private final _tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/MutableStateFlow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;"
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

.field private final context:Landroid/content/Context;

.field private final indexedVideosFlow:Lkotlinx/coroutines/flow/Flow;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Lkotlinx/coroutines/flow/Flow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/storage/db/VideoEntity;",
            ">;>;"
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

.field private final videoScanner:Lcom/example/localcast/storage/VideoFileScannerService;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    const/16 v0, 0x8

    sput v0, Lcom/example/localcast/storage/MediaRepository;->$stable:I

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 7
    .param p1, "context"    # Landroid/content/Context;

    const-string v0, "context"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcom/example/localcast/storage/MediaRepository;->context:Landroid/content/Context;

    .line 23
    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v0

    invoke-static {v0}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_authorizedFolders:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 24
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_authorizedFolders:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v0}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->authorizedFolders:Lkotlinx/coroutines/flow/StateFlow;

    .line 26
    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v0

    invoke-static {v0}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_mediaItems:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 27
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_mediaItems:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v0}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->mediaItems:Lkotlinx/coroutines/flow/StateFlow;

    .line 29
    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v0

    invoke-static {v0}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 30
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v0}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->transfers:Lkotlinx/coroutines/flow/StateFlow;

    .line 32
    invoke-static {}, Lkotlin/collections/CollectionsKt;->emptyList()Ljava/util/List;

    move-result-object v0

    invoke-static {v0}, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;

    .line 33
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v0}, Lkotlinx/coroutines/flow/FlowKt;->asStateFlow(Lkotlinx/coroutines/flow/MutableStateFlow;)Lkotlinx/coroutines/flow/StateFlow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->tvDownloads:Lkotlinx/coroutines/flow/StateFlow;

    .line 35
    nop

    .line 36
    :try_start_0
    invoke-virtual {p0}, Lcom/example/localcast/storage/MediaRepository;->loadTvDownloadedFiles()Ljava/util/List;
    :try_end_0
    .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_0

    :catch_0
    move-exception v0

    :goto_0
    .line 37
    nop

    .line 39
    new-instance v1, Lcom/example/localcast/storage/VideoFileScannerService;

    iget-object v2, p0, Lcom/example/localcast/storage/MediaRepository;->context:Landroid/content/Context;

    const/4 v5, 0x6

    const/4 v6, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    invoke-direct/range {v1 .. v6}, Lcom/example/localcast/storage/VideoFileScannerService;-><init>(Landroid/content/Context;Landroid/content/ContentResolver;Lcom/example/localcast/storage/db/VideoDao;ILkotlin/jvm/internal/DefaultConstructorMarker;)V

    iput-object v1, p0, Lcom/example/localcast/storage/MediaRepository;->videoScanner:Lcom/example/localcast/storage/VideoFileScannerService;

    .line 40
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->videoScanner:Lcom/example/localcast/storage/VideoFileScannerService;

    invoke-virtual {v0}, Lcom/example/localcast/storage/VideoFileScannerService;->observeAllVideos()Lkotlinx/coroutines/flow/Flow;

    move-result-object v0

    iput-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->indexedVideosFlow:Lkotlinx/coroutines/flow/Flow;

    .line 21
    return-void
.end method

.method public static final synthetic access$getContext$p(Lcom/example/localcast/storage/MediaRepository;)Landroid/content/Context;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/storage/MediaRepository;

    .line 21
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->context:Landroid/content/Context;

    return-object v0
.end method

.method public static final synthetic access$get_authorizedFolders$p(Lcom/example/localcast/storage/MediaRepository;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/storage/MediaRepository;

    .line 21
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_authorizedFolders:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static final synthetic access$get_mediaItems$p(Lcom/example/localcast/storage/MediaRepository;)Lkotlinx/coroutines/flow/MutableStateFlow;
    .locals 1
    .param p0, "$this"    # Lcom/example/localcast/storage/MediaRepository;

    .line 21
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_mediaItems:Lkotlinx/coroutines/flow/MutableStateFlow;

    return-object v0
.end method

.method public static synthetic addPickedMedia$default(Lcom/example/localcast/storage/MediaRepository;Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;JJILjava/lang/Object;)V
    .locals 10

    .line 232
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

    invoke-virtual/range {v2 .. v9}, Lcom/example/localcast/storage/MediaRepository;->addPickedMedia(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;JJ)V

    return-void
.end method

.method private final guessMimeType(Ljava/lang/String;)Ljava/lang/String;
    .locals 2
    .param p1, "filename"    # Ljava/lang/String;

    .line 402
    const/16 v0, 0x2e

    const-string v1, ""

    invoke-static {p1, v0, v1}, Lkotlin/text/StringsKt;->substringAfterLast(Ljava/lang/String;CLjava/lang/String;)Ljava/lang/String;

    move-result-object v0

    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {v0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v0

    const-string v1, "toLowerCase(...)"

    invoke-static {v0, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    .line 403
    .local v0, "ext":Ljava/lang/String;
    invoke-static {}, Landroid/webkit/MimeTypeMap;->getSingleton()Landroid/webkit/MimeTypeMap;

    move-result-object v1

    invoke-virtual {v1, v0}, Landroid/webkit/MimeTypeMap;->getMimeTypeFromExtension(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    if-nez v1, :cond_0

    const-string v1, "video/mp4"

    :cond_0
    return-object v1
.end method

.method private final scanDirectoryForVideos(Ljava/io/File;Ljava/util/List;)V
    .locals 39
    .param p1, "dir"    # Ljava/io/File;
    .param p2, "list"    # Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/io/File;",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;)V"
        }
    .end annotation

    .line 372
    move-object/from16 v0, p2

    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->exists()Z

    move-result v1

    if-eqz v1, :cond_9

    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->isDirectory()Z

    move-result v1

    if-nez v1, :cond_0

    move-object/from16 v7, p0

    goto/16 :goto_4

    .line 373
    :cond_0
    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->listFiles()[Ljava/io/File;

    move-result-object v1

    if-nez v1, :cond_1

    return-void

    .line 374
    .local v1, "files":[Ljava/io/File;
    :cond_1
    array-length v2, v1

    const/4 v3, 0x0

    move v4, v3

    :goto_0
    if-ge v4, v2, :cond_8

    aget-object v5, v1, v4

    .line 375
    .local v5, "file":Ljava/io/File;
    invoke-virtual {v5}, Ljava/io/File;->isFile()Z

    move-result v6

    if-eqz v6, :cond_7

    invoke-virtual {v5}, Ljava/io/File;->length()J

    move-result-wide v6

    const-wide/16 v8, 0x0

    cmp-long v6, v6, v8

    if-lez v6, :cond_7

    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v6

    const-string v7, "getName(...)"

    invoke-static {v6, v7}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v8, ".tmp"

    const/4 v9, 0x2

    const/4 v10, 0x0

    invoke-static {v6, v8, v3, v9, v10}, Lkotlin/text/StringsKt;->endsWith$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z

    move-result v6

    if-nez v6, :cond_7

    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v6

    invoke-static {v6, v7}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    check-cast v6, Ljava/lang/CharSequence;

    const-string v8, ".part"

    check-cast v8, Ljava/lang/CharSequence;

    invoke-static {v6, v8, v3, v9, v10}, Lkotlin/text/StringsKt;->contains$default(Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z

    move-result v6

    if-nez v6, :cond_7

    .line 376
    invoke-static {v5}, Lkotlin/jvm/internal/Intrinsics;->checkNotNull(Ljava/lang/Object;)V

    invoke-static {v5}, Lkotlin/io/FilesKt;->getExtension(Ljava/io/File;)Ljava/lang/String;

    move-result-object v6

    sget-object v8, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {v6, v8}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v6

    const-string v8, "toLowerCase(...)"

    invoke-static {v6, v8}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    .line 377
    .local v6, "ext":Ljava/lang/String;
    const/16 v8, 0x9

    new-array v8, v8, [Ljava/lang/String;

    const-string v10, "mp4"

    aput-object v10, v8, v3

    const-string v10, "mkv"

    const/4 v11, 0x1

    aput-object v10, v8, v11

    const-string v10, "avi"

    aput-object v10, v8, v9

    const/4 v9, 0x3

    const-string v10, "mov"

    aput-object v10, v8, v9

    const/4 v9, 0x4

    const-string v10, "webm"

    aput-object v10, v8, v9

    const/4 v9, 0x5

    const-string v10, "ts"

    aput-object v10, v8, v9

    const/4 v9, 0x6

    const-string v10, "flv"

    aput-object v10, v8, v9

    const/4 v9, 0x7

    const-string v10, "3gp"

    aput-object v10, v8, v9

    const/16 v9, 0x8

    const-string v10, "m4v"

    aput-object v10, v8, v9

    invoke-static {v8}, Lkotlin/collections/CollectionsKt;->listOf([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v8

    invoke-interface {v8, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_6

    .line 378
    move-object v8, v0

    check-cast v8, Ljava/lang/Iterable;

    .local v8, "$this$none\\1":Ljava/lang/Iterable;
    const/4 v9, 0x0

    .line 436
    .local v9, "$i$f$none\\1\\378":I
    instance-of v10, v8, Ljava/util/Collection;

    if-eqz v10, :cond_2

    move-object v10, v8

    check-cast v10, Ljava/util/Collection;

    invoke-interface {v10}, Ljava/util/Collection;->isEmpty()Z

    move-result v10

    if-eqz v10, :cond_2

    goto :goto_2

    .line 437
    :cond_2
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :goto_1
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v12

    if-eqz v12, :cond_4

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v12

    .local v12, "element\\1":Ljava/lang/Object;
    move-object v13, v12

    check-cast v13, Lcom/example/localcast/model/MediaItem;

    .local v13, "it\\2":Lcom/example/localcast/model/MediaItem;
    const/4 v14, 0x0

    .line 378
    .local v14, "$i$a$-none-MediaRepository$scanDirectoryForVideos$1\\2\\437\\0":I
    invoke-virtual {v13}, Lcom/example/localcast/model/MediaItem;->getName()Ljava/lang/String;

    move-result-object v15

    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v3

    invoke-static {v15, v3}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v3

    .line 437
    .end local v13    # "it\\2":Lcom/example/localcast/model/MediaItem;
    .end local v14    # "$i$a$-none-MediaRepository$scanDirectoryForVideos$1\\2\\437\\0":I
    if-eqz v3, :cond_3

    const/4 v11, 0x0

    goto :goto_2

    :cond_3
    const/4 v3, 0x0

    goto :goto_1

    .line 438
    .end local v12    # "element\\1":Ljava/lang/Object;
    :cond_4
    nop

    .line 378
    .end local v8    # "$this$none\\1":Ljava/lang/Iterable;
    .end local v9    # "$i$f$none\\1\\378":I
    :goto_2
    if-eqz v11, :cond_5

    .line 379
    nop

    .line 381
    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v3

    new-instance v8, Ljava/lang/StringBuilder;

    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    const-string v9, "local_tv_"

    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v8

    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v17

    .line 382
    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v3

    invoke-static {v3, v7}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    .line 383
    sget-object v19, Lcom/example/localcast/model/MediaType;->VIDEO:Lcom/example/localcast/model/MediaType;

    .line 384
    invoke-virtual {v5}, Ljava/io/File;->length()J

    move-result-wide v20

    .line 387
    invoke-virtual {v5}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v8

    invoke-static {v8, v7}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    move-object/from16 v7, p0

    invoke-direct {v7, v8}, Lcom/example/localcast/storage/MediaRepository;->guessMimeType(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v25

    .line 388
    invoke-static {v5}, Landroid/net/Uri;->fromFile(Ljava/io/File;)Landroid/net/Uri;

    move-result-object v8

    invoke-virtual {v8}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v29

    .line 389
    invoke-static {v5}, Landroid/net/Uri;->fromFile(Ljava/io/File;)Landroid/net/Uri;

    move-result-object v8

    invoke-virtual {v8}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v28

    .line 380
    new-instance v16, Lcom/example/localcast/model/MediaItem;

    .line 381
    nop

    .line 382
    nop

    .line 383
    nop

    .line 384
    nop

    .line 385
    nop

    .line 386
    nop

    .line 387
    nop

    .line 380
    nop

    .line 390
    nop

    .line 389
    nop

    .line 388
    nop

    .line 391
    nop

    .line 392
    nop

    .line 380
    const v37, 0x1e080

    const/16 v38, 0x0

    const-wide/32 v22, 0x927c0

    const-string v24, "TV Local"

    const/16 v26, 0x0

    const-string v27, "TV Movies Storage"

    const-string v30, "Downloaded Video"

    const/16 v31, 0x0

    const/16 v32, 0x0

    const/16 v33, 0x0

    const/16 v34, 0x0

    const-wide/16 v35, 0x0

    move-object/from16 v18, v3

    invoke-direct/range {v16 .. v38}, Lcom/example/localcast/model/MediaItem;-><init>(Ljava/lang/String;Ljava/lang/String;Lcom/example/localcast/model/MediaType;JJLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;JILkotlin/jvm/internal/DefaultConstructorMarker;)V

    .line 379
    move-object/from16 v3, v16

    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_3

    .line 378
    :cond_5
    move-object/from16 v7, p0

    goto :goto_3

    .line 377
    :cond_6
    move-object/from16 v7, p0

    goto :goto_3

    .line 375
    .end local v6    # "ext":Ljava/lang/String;
    :cond_7
    move-object/from16 v7, p0

    .line 374
    .end local v5    # "file":Ljava/io/File;
    :goto_3
    add-int/lit8 v4, v4, 0x1

    const/4 v3, 0x0

    goto/16 :goto_0

    .line 399
    :cond_8
    move-object/from16 v7, p0

    return-void

    .line 372
    .end local v1    # "files":[Ljava/io/File;
    :cond_9
    move-object/from16 v7, p0

    :goto_4
    return-void
.end method

.method public static synthetic updateTransferProgress$default(Lcom/example/localcast/storage/MediaRepository;Ljava/lang/String;JJJILjava/lang/Object;)V
    .locals 10

    .line 276
    and-int/lit8 v0, p8, 0x8

    if-eqz v0, :cond_0

    const-wide/16 v0, -0x1

    move-wide v8, v0

    goto :goto_0

    :cond_0
    move-wide/from16 v8, p6

    :goto_0
    move-object v2, p0

    move-object v3, p1

    move-wide v4, p2

    move-wide v6, p4

    invoke-virtual/range {v2 .. v9}, Lcom/example/localcast/storage/MediaRepository;->updateTransferProgress(Ljava/lang/String;JJJ)V

    return-void
.end method


# virtual methods
.method public final addPickedMedia(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;JJ)V
    .locals 24
    .param p1, "uri"    # Landroid/net/Uri;
    .param p2, "mimeType"    # Ljava/lang/String;
    .param p3, "name"    # Ljava/lang/String;
    .param p4, "sizeBytes"    # J
    .param p6, "durationMs"    # J

    move-object/from16 v0, p0

    move-object/from16 v10, p2

    const-string v1, "uri"

    move-object/from16 v2, p1

    invoke-static {v2, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v1, "mimeType"

    invoke-static {v10, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v1, "name"

    move-object/from16 v3, p3

    invoke-static {v3, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 233
    nop

    .line 234
    const-string v1, "video/"

    const/4 v4, 0x0

    const/4 v5, 0x2

    const/4 v6, 0x0

    invoke-static {v10, v1, v4, v5, v6}, Lkotlin/text/StringsKt;->startsWith$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_0

    sget-object v1, Lcom/example/localcast/model/MediaType;->VIDEO:Lcom/example/localcast/model/MediaType;

    move-object v4, v1

    goto :goto_0

    .line 235
    :cond_0
    const-string v1, "image/"

    invoke-static {v10, v1, v4, v5, v6}, Lkotlin/text/StringsKt;->startsWith$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_1

    sget-object v1, Lcom/example/localcast/model/MediaType;->PHOTO:Lcom/example/localcast/model/MediaType;

    move-object v4, v1

    goto :goto_0

    .line 236
    :cond_1
    const-string v1, "audio/"

    invoke-static {v10, v1, v4, v5, v6}, Lkotlin/text/StringsKt;->startsWith$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_2

    sget-object v1, Lcom/example/localcast/model/MediaType;->AUDIO:Lcom/example/localcast/model/MediaType;

    move-object v4, v1

    goto :goto_0

    .line 237
    :cond_2
    sget-object v1, Lcom/example/localcast/model/MediaType;->DOCUMENT:Lcom/example/localcast/model/MediaType;

    move-object v4, v1

    .line 233
    :goto_0
    nop

    .line 240
    .local v4, "type":Lcom/example/localcast/model/MediaType;
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v7

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "saf_picked_"

    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1, v7, v8}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    .line 246
    invoke-virtual {v2}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v14

    .line 247
    sget-object v5, Lcom/example/localcast/model/MediaType;->PHOTO:Lcom/example/localcast/model/MediaType;

    if-eq v4, v5, :cond_3

    sget-object v5, Lcom/example/localcast/model/MediaType;->VIDEO:Lcom/example/localcast/model/MediaType;

    if-ne v4, v5, :cond_4

    :cond_3
    invoke-virtual {v2}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v6

    :cond_4
    move-object v13, v6

    .line 249
    const-string v5, "/"

    const-string v6, ""

    invoke-static {v10, v5, v6}, Lkotlin/text/StringsKt;->substringAfterLast(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v15

    .line 239
    move-object v2, v1

    new-instance v1, Lcom/example/localcast/model/MediaItem;

    .line 240
    nop

    .line 241
    nop

    .line 242
    nop

    .line 243
    nop

    .line 244
    nop

    .line 239
    nop

    .line 245
    nop

    .line 239
    nop

    .line 248
    nop

    .line 247
    nop

    .line 246
    nop

    .line 249
    nop

    .line 250
    nop

    .line 239
    const v22, 0x1e0a0

    const/16 v23, 0x0

    const/4 v9, 0x0

    const/4 v11, 0x0

    const-string v12, "Phone Storage"

    const/16 v16, 0x0

    const/16 v17, 0x0

    const/16 v18, 0x0

    const/16 v19, 0x0

    const-wide/16 v20, 0x0

    move-wide/from16 v5, p4

    move-wide/from16 v7, p6

    invoke-direct/range {v1 .. v23}, Lcom/example/localcast/model/MediaItem;-><init>(Ljava/lang/String;Ljava/lang/String;Lcom/example/localcast/model/MediaType;JJLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;JILkotlin/jvm/internal/DefaultConstructorMarker;)V

    .line 252
    .local v1, "item":Lcom/example/localcast/model/MediaItem;
    iget-object v2, v0, Lcom/example/localcast/storage/MediaRepository;->_mediaItems:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v1}, Lkotlin/collections/CollectionsKt;->listOf(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v3

    check-cast v3, Ljava/util/Collection;

    iget-object v5, v0, Lcom/example/localcast/storage/MediaRepository;->_mediaItems:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Iterable;

    .local v5, "$this$filter\\1":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 407
    .local v6, "$i$f$filter\\1\\252":I
    new-instance v7, Ljava/util/ArrayList;

    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    check-cast v7, Ljava/util/Collection;

    .local v7, "destination\\2":Ljava/util/Collection;
    move-object v8, v5

    .local v8, "$this$filterTo\\2":Ljava/lang/Iterable;
    const/4 v9, 0x0

    .line 408
    .local v9, "$i$f$filterTo\\2\\407":I
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :cond_5
    :goto_1
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_6

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    .local v11, "element\\2":Ljava/lang/Object;
    move-object v12, v11

    check-cast v12, Lcom/example/localcast/model/MediaItem;

    .local v12, "it\\3":Lcom/example/localcast/model/MediaItem;
    const/4 v13, 0x0

    .line 252
    .local v13, "$i$a$-filter-MediaRepository$addPickedMedia$1\\3\\408\\0":I
    invoke-virtual {v12}, Lcom/example/localcast/model/MediaItem;->getContentUri()Ljava/lang/String;

    move-result-object v14

    invoke-virtual/range {p1 .. p1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v15

    invoke-static {v14, v15}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v14

    .line 408
    .end local v12    # "it\\3":Lcom/example/localcast/model/MediaItem;
    .end local v13    # "$i$a$-filter-MediaRepository$addPickedMedia$1\\3\\408\\0":I
    if-nez v14, :cond_5

    invoke-interface {v7, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_1

    .line 409
    .end local v11    # "element\\2":Ljava/lang/Object;
    :cond_6
    nop

    .end local v7    # "destination\\2":Ljava/util/Collection;
    .end local v8    # "$this$filterTo\\2":Ljava/lang/Iterable;
    .end local v9    # "$i$f$filterTo\\2\\407":I
    check-cast v7, Ljava/util/List;

    .line 407
    nop

    .end local v5    # "$this$filter\\1":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filter\\1\\252":I
    check-cast v7, Ljava/lang/Iterable;

    .line 252
    invoke-static {v3, v7}, Lkotlin/collections/CollectionsKt;->plus(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v3

    invoke-interface {v2, v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 253
    return-void
.end method

.method public final addSafAuthorizedFolder(Landroid/net/Uri;Ljava/lang/String;)V
    .locals 7
    .param p1, "uri"    # Landroid/net/Uri;
    .param p2, "folderName"    # Ljava/lang/String;

    const-string v0, "uri"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "folderName"

    invoke-static {p2, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 262
    new-instance v1, Lcom/example/localcast/model/MediaFolder;

    .line 263
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "saf_"

    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    .line 264
    nop

    .line 265
    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v4

    const-string v0, "toString(...)"

    invoke-static {v4, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    .line 266
    nop

    .line 267
    nop

    .line 262
    const/4 v5, 0x0

    const/4 v6, 0x1

    move-object v3, p2

    .end local p2    # "folderName":Ljava/lang/String;
    .local v3, "folderName":Ljava/lang/String;
    invoke-direct/range {v1 .. v6}, Lcom/example/localcast/model/MediaFolder;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZ)V

    .line 269
    .local v1, "newFolder":Lcom/example/localcast/model/MediaFolder;
    iget-object p2, p0, Lcom/example/localcast/storage/MediaRepository;->_authorizedFolders:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_authorizedFolders:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/util/Collection;

    invoke-static {v0, v1}, Lkotlin/collections/CollectionsKt;->plus(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    move-result-object v0

    invoke-interface {p2, v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->context:Landroid/content/Context;

    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v2

    const/4 v5, 0x1

    invoke-static {v0, v3, v2, v5}, Lcom/example/localcast/util/FolderAccessHelper;->setFolderAuthorized(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Z)V

    .line 270
    return-void
.end method

.method public final addTransfer(Lcom/example/localcast/model/TransferItem;)V
    .locals 13
    .param p1, "item"    # Lcom/example/localcast/model/TransferItem;

    const-string v0, "item"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 273
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {p1}, Lkotlin/collections/CollectionsKt;->listOf(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v1

    check-cast v1, Ljava/util/Collection;

    iget-object v2, p0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Iterable;

    .local v2, "$this$filter\\1":Ljava/lang/Iterable;
    const/4 v3, 0x0

    .line 414
    .local v3, "$i$f$filter\\1\\273":I
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    check-cast v4, Ljava/util/Collection;

    .local v4, "destination\\2":Ljava/util/Collection;
    move-object v5, v2

    .local v5, "$this$filterTo\\2":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 415
    .local v6, "$i$f$filterTo\\2\\414":I
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :cond_0
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_1

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    .local v8, "element\\2":Ljava/lang/Object;
    move-object v9, v8

    check-cast v9, Lcom/example/localcast/model/TransferItem;

    .local v9, "it\\3":Lcom/example/localcast/model/TransferItem;
    const/4 v10, 0x0

    .line 273
    .local v10, "$i$a$-filter-MediaRepository$addTransfer$1\\3\\415\\0":I
    invoke-virtual {v9}, Lcom/example/localcast/model/TransferItem;->getId()Ljava/lang/String;

    move-result-object v11

    invoke-virtual {p1}, Lcom/example/localcast/model/TransferItem;->getId()Ljava/lang/String;

    move-result-object v12

    invoke-static {v11, v12}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v11

    .line 415
    .end local v9    # "it\\3":Lcom/example/localcast/model/TransferItem;
    .end local v10    # "$i$a$-filter-MediaRepository$addTransfer$1\\3\\415\\0":I
    if-nez v11, :cond_0

    invoke-interface {v4, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 416
    .end local v8    # "element\\2":Ljava/lang/Object;
    :cond_1
    nop

    .end local v4    # "destination\\2":Ljava/util/Collection;
    .end local v5    # "$this$filterTo\\2":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filterTo\\2\\414":I
    check-cast v4, Ljava/util/List;

    .line 414
    nop

    .end local v2    # "$this$filter\\1":Ljava/lang/Iterable;
    .end local v3    # "$i$f$filter\\1\\273":I
    check-cast v4, Ljava/lang/Iterable;

    .line 273
    invoke-static {v1, v4}, Lkotlin/collections/CollectionsKt;->plus(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v1

    invoke-interface {v0, v1}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 274
    return-void
.end method

.method public final addTvDownloadedFile(Ljava/io/File;Lcom/example/localcast/model/MediaItem;)V
    .locals 26
    .param p1, "file"    # Ljava/io/File;
    .param p2, "originalItem"    # Lcom/example/localcast/model/MediaItem;

    move-object/from16 v0, p0

    const-string v1, "file"

    move-object/from16 v2, p1

    invoke-static {v2, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v1, "originalItem"

    move-object/from16 v3, p2

    invoke-static {v3, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 318
    invoke-virtual {v2}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v1

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "local_tv_"

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    .line 319
    invoke-virtual {v3}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v21

    .line 320
    invoke-virtual {v2}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v5

    const-string v1, "getName(...)"

    invoke-static {v5, v1}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullExpressionValue(Ljava/lang/Object;Ljava/lang/String;)V

    .line 321
    invoke-static {v2}, Landroid/net/Uri;->fromFile(Ljava/io/File;)Landroid/net/Uri;

    move-result-object v1

    invoke-virtual {v1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v16

    .line 322
    invoke-static {v2}, Landroid/net/Uri;->fromFile(Ljava/io/File;)Landroid/net/Uri;

    move-result-object v1

    invoke-virtual {v1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    move-result-object v15

    .line 323
    invoke-virtual {v2}, Ljava/io/File;->length()J

    move-result-wide v7

    .line 317
    nop

    .line 318
    nop

    .line 320
    nop

    .line 317
    nop

    .line 323
    nop

    .line 317
    nop

    .line 324
    nop

    .line 322
    nop

    .line 321
    nop

    .line 325
    nop

    .line 326
    nop

    .line 317
    nop

    .line 319
    nop

    .line 317
    const v24, 0x160f4

    const/16 v25, 0x0

    const/4 v6, 0x0

    const-wide/16 v9, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const-string v14, "TV Movies Storage"

    const-string v17, "Downloaded Video"

    const/16 v18, 0x0

    const/16 v19, 0x0

    const/16 v20, 0x0

    const-wide/16 v22, 0x0

    invoke-static/range {v3 .. v25}, Lcom/example/localcast/model/MediaItem;->copy$default(Lcom/example/localcast/model/MediaItem;Ljava/lang/String;Ljava/lang/String;Lcom/example/localcast/model/MediaType;JJLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;JILjava/lang/Object;)Lcom/example/localcast/model/MediaItem;

    move-result-object v1

    .line 328
    .local v1, "downloadedItem":Lcom/example/localcast/model/MediaItem;
    iget-object v3, v0, Lcom/example/localcast/storage/MediaRepository;->_tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-static {v1}, Lkotlin/collections/CollectionsKt;->listOf(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v4

    check-cast v4, Ljava/util/Collection;

    iget-object v5, v0, Lcom/example/localcast/storage/MediaRepository;->_tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ljava/lang/Iterable;

    .local v5, "$this$filter\\1":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 429
    .local v6, "$i$f$filter\\1\\328":I
    new-instance v7, Ljava/util/ArrayList;

    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    check-cast v7, Ljava/util/Collection;

    .local v7, "destination\\2":Ljava/util/Collection;
    move-object v8, v5

    .local v8, "$this$filterTo\\2":Ljava/lang/Iterable;
    const/4 v9, 0x0

    .line 430
    .local v9, "$i$f$filterTo\\2\\429":I
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v10

    :cond_0
    :goto_0
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    move-result v11

    if-eqz v11, :cond_1

    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v11

    .local v11, "element\\2":Ljava/lang/Object;
    move-object v12, v11

    check-cast v12, Lcom/example/localcast/model/MediaItem;

    .local v12, "it\\3":Lcom/example/localcast/model/MediaItem;
    const/4 v13, 0x0

    .line 328
    .local v13, "$i$a$-filter-MediaRepository$addTvDownloadedFile$1\\3\\430\\0":I
    invoke-virtual {v12}, Lcom/example/localcast/model/MediaItem;->getName()Ljava/lang/String;

    move-result-object v14

    invoke-virtual {v2}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v15

    invoke-static {v14, v15}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v14

    .line 430
    .end local v12    # "it\\3":Lcom/example/localcast/model/MediaItem;
    .end local v13    # "$i$a$-filter-MediaRepository$addTvDownloadedFile$1\\3\\430\\0":I
    if-nez v14, :cond_0

    invoke-interface {v7, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 431
    .end local v11    # "element\\2":Ljava/lang/Object;
    :cond_1
    nop

    .end local v7    # "destination\\2":Ljava/util/Collection;
    .end local v8    # "$this$filterTo\\2":Ljava/lang/Iterable;
    .end local v9    # "$i$f$filterTo\\2\\429":I
    check-cast v7, Ljava/util/List;

    .line 429
    nop

    .end local v5    # "$this$filter\\1":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filter\\1\\328":I
    check-cast v7, Ljava/lang/Iterable;

    .line 328
    invoke-static {v4, v7}, Lkotlin/collections/CollectionsKt;->plus(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    move-result-object v4

    invoke-interface {v3, v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 329
    return-void
.end method

.method public final completeTransfer(Ljava/lang/String;J)V
    .locals 28
    .param p1, "id"    # Ljava/lang/String;
    .param p2, "finalSize"    # J

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    const-string v2, "id"

    invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 291
    iget-object v2, v0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v3, v0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Iterable;

    .local v3, "$this$map\\1":Ljava/lang/Iterable;
    const/4 v4, 0x0

    .line 421
    .local v4, "$i$f$map\\1\\291":I
    new-instance v5, Ljava/util/ArrayList;

    const/16 v6, 0xa

    invoke-static {v3, v6}, Lkotlin/collections/CollectionsKt;->collectionSizeOrDefault(Ljava/lang/Iterable;I)I

    move-result v6

    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    check-cast v5, Ljava/util/Collection;

    .local v5, "destination\\2":Ljava/util/Collection;
    move-object v6, v3

    .local v6, "$this$mapTo\\2":Ljava/lang/Iterable;
    const/4 v7, 0x0

    .line 422
    .local v7, "$i$f$mapTo\\2\\421":I
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_2

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    .line 423
    .local v9, "item\\2":Ljava/lang/Object;
    move-object v10, v9

    check-cast v10, Lcom/example/localcast/model/TransferItem;

    .local v10, "it\\3":Lcom/example/localcast/model/TransferItem;
    const/16 v27, 0x0

    .line 292
    .local v27, "$i$a$-map-MediaRepository$completeTransfer$1\\3\\423\\0":I
    invoke-virtual {v10}, Lcom/example/localcast/model/TransferItem;->getId()Ljava/lang/String;

    move-result-object v11

    invoke-static {v11, v1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_1

    .line 293
    invoke-virtual {v10}, Lcom/example/localcast/model/TransferItem;->getTotalBytes()J

    move-result-wide v11

    const-wide/16 v13, 0x0

    cmp-long v11, v11, v13

    if-lez v11, :cond_0

    invoke-virtual {v10}, Lcom/example/localcast/model/TransferItem;->getTotalBytes()J

    move-result-wide v11

    move-wide v14, v11

    goto :goto_1

    :cond_0
    move-wide/from16 v14, p2

    .line 294
    .local v14, "total\\3":J
    :goto_1
    nop

    .line 295
    nop

    .line 296
    nop

    .line 297
    nop

    .line 298
    sget-object v20, Lcom/example/localcast/model/TransferStatus;->COMPLETED:Lcom/example/localcast/model/TransferStatus;

    .line 294
    const/16 v25, 0x387

    const/16 v26, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const-wide/16 v18, 0x0

    const/16 v21, 0x0

    const-wide/16 v22, 0x0

    const/16 v24, 0x0

    move-wide/from16 v16, v14

    invoke-static/range {v10 .. v26}, Lcom/example/localcast/model/TransferItem;->copy$default(Lcom/example/localcast/model/TransferItem;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJJLcom/example/localcast/model/TransferStatus;ZJLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/TransferItem;

    move-result-object v11

    move-object v10, v11

    .end local v14    # "total\\3":J
    goto :goto_2

    .line 300
    :cond_1
    nop

    .line 423
    .end local v10    # "it\\3":Lcom/example/localcast/model/TransferItem;
    .end local v27    # "$i$a$-map-MediaRepository$completeTransfer$1\\3\\423\\0":I
    :goto_2
    invoke-interface {v5, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 424
    .end local v9    # "item\\2":Ljava/lang/Object;
    :cond_2
    nop

    .end local v5    # "destination\\2":Ljava/util/Collection;
    .end local v6    # "$this$mapTo\\2":Ljava/lang/Iterable;
    .end local v7    # "$i$f$mapTo\\2\\421":I
    check-cast v5, Ljava/util/List;

    .line 421
    nop

    .line 291
    .end local v3    # "$this$map\\1":Ljava/lang/Iterable;
    .end local v4    # "$i$f$map\\1\\291":I
    invoke-interface {v2, v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 302
    return-void
.end method

.method public final deleteTvDownloadedFile(Ljava/lang/String;)V
    .locals 12
    .param p1, "id"    # Ljava/lang/String;

    const-string v0, "id"

    invoke-static {p1, v0}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 332
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->_tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/Iterable;

    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :cond_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_1

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    move-object v2, v1

    check-cast v2, Lcom/example/localcast/model/MediaItem;

    .line 432
    .local v2, "it\\2":Lcom/example/localcast/model/MediaItem;
    const/4 v3, 0x0

    .line 332
    .local v3, "$i$a$-find-MediaRepository$deleteTvDownloadedFile$item$1\\2\\332\\0":I
    invoke-virtual {v2}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v4

    invoke-static {v4, p1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v2

    .end local v2    # "it\\2":Lcom/example/localcast/model/MediaItem;
    .end local v3    # "$i$a$-find-MediaRepository$deleteTvDownloadedFile$item$1\\2\\332\\0":I
    if-eqz v2, :cond_0

    goto :goto_0

    :cond_1
    const/4 v1, 0x0

    :goto_0
    move-object v0, v1

    check-cast v0, Lcom/example/localcast/model/MediaItem;

    .line 333
    .local v0, "item":Lcom/example/localcast/model/MediaItem;
    if-eqz v0, :cond_3

    invoke-virtual {v0}, Lcom/example/localcast/model/MediaItem;->getContentUri()Ljava/lang/String;

    move-result-object v1

    if-eqz v1, :cond_3

    .line 334
    nop

    .line 335
    :try_start_0
    invoke-virtual {v0}, Lcom/example/localcast/model/MediaItem;->getContentUri()Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object v1

    .line 336
    .local v1, "uri":Landroid/net/Uri;
    new-instance v2, Ljava/io/File;

    invoke-virtual {v1}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    move-result-object v3

    if-nez v3, :cond_2

    const-string v3, ""

    :cond_2
    invoke-direct {v2, v3}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 337
    .local v2, "file":Ljava/io/File;
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    move-result v3

    if-eqz v3, :cond_3

    .line 338
    invoke-virtual {v2}, Ljava/io/File;->delete()Z
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    goto :goto_1

    .line 340
    .end local v1    # "uri":Landroid/net/Uri;
    .end local v2    # "file":Ljava/io/File;
    :catch_0
    move-exception v1

    .line 342
    :cond_3
    :goto_1
    iget-object v1, p0, Lcom/example/localcast/storage/MediaRepository;->_tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v2, p0, Lcom/example/localcast/storage/MediaRepository;->_tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v2}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/Iterable;

    .local v2, "$this$filter\\3":Ljava/lang/Iterable;
    const/4 v3, 0x0

    .line 433
    .local v3, "$i$f$filter\\3\\342":I
    new-instance v4, Ljava/util/ArrayList;

    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    check-cast v4, Ljava/util/Collection;

    .local v4, "destination\\4":Ljava/util/Collection;
    move-object v5, v2

    .local v5, "$this$filterTo\\4":Ljava/lang/Iterable;
    const/4 v6, 0x0

    .line 434
    .local v6, "$i$f$filterTo\\4\\433":I
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v7

    :cond_4
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    move-result v8

    if-eqz v8, :cond_5

    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v8

    .local v8, "element\\4":Ljava/lang/Object;
    move-object v9, v8

    check-cast v9, Lcom/example/localcast/model/MediaItem;

    .local v9, "it\\5":Lcom/example/localcast/model/MediaItem;
    const/4 v10, 0x0

    .line 342
    .local v10, "$i$a$-filter-MediaRepository$deleteTvDownloadedFile$2\\5\\434\\0":I
    invoke-virtual {v9}, Lcom/example/localcast/model/MediaItem;->getId()Ljava/lang/String;

    move-result-object v11

    invoke-static {v11, p1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v11

    .line 434
    .end local v9    # "it\\5":Lcom/example/localcast/model/MediaItem;
    .end local v10    # "$i$a$-filter-MediaRepository$deleteTvDownloadedFile$2\\5\\434\\0":I
    if-nez v11, :cond_4

    invoke-interface {v4, v8}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_2

    .line 435
    .end local v8    # "element\\4":Ljava/lang/Object;
    :cond_5
    nop

    .end local v4    # "destination\\4":Ljava/util/Collection;
    .end local v5    # "$this$filterTo\\4":Ljava/lang/Iterable;
    .end local v6    # "$i$f$filterTo\\4\\433":I
    check-cast v4, Ljava/util/List;

    .line 433
    nop

    .line 342
    .end local v2    # "$this$filter\\3":Ljava/lang/Iterable;
    .end local v3    # "$i$f$filter\\3\\342":I
    invoke-interface {v1, v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 343
    return-void
.end method

.method public final failTransfer(Ljava/lang/String;Ljava/lang/String;)V
    .locals 27
    .param p1, "id"    # Ljava/lang/String;
    .param p2, "errorMessage"    # Ljava/lang/String;

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    const-string v2, "id"

    invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v2, "errorMessage"

    move-object/from16 v3, p2

    invoke-static {v3, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 305
    iget-object v2, v0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v4, v0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v4}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/Iterable;

    .local v4, "$this$map\\1":Ljava/lang/Iterable;
    const/16 v20, 0x0

    .line 425
    .local v20, "$i$f$map\\1\\305":I
    new-instance v5, Ljava/util/ArrayList;

    const/16 v6, 0xa

    invoke-static {v4, v6}, Lkotlin/collections/CollectionsKt;->collectionSizeOrDefault(Ljava/lang/Iterable;I)I

    move-result v6

    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    check-cast v5, Ljava/util/Collection;

    .local v5, "destination\\2":Ljava/util/Collection;
    move-object/from16 v21, v4

    .local v21, "$this$mapTo\\2":Ljava/lang/Iterable;
    const/16 v22, 0x0

    .line 426
    .local v22, "$i$f$mapTo\\2\\425":I
    invoke-interface/range {v21 .. v21}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v23

    :goto_0
    invoke-interface/range {v23 .. v23}, Ljava/util/Iterator;->hasNext()Z

    move-result v6

    if-eqz v6, :cond_1

    invoke-interface/range {v23 .. v23}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v24

    .line 427
    .local v24, "item\\2":Ljava/lang/Object;
    move-object/from16 v3, v24

    check-cast v3, Lcom/example/localcast/model/TransferItem;

    .local v3, "it\\3":Lcom/example/localcast/model/TransferItem;
    const/16 v25, 0x0

    .line 306
    .local v25, "$i$a$-map-MediaRepository$failTransfer$1\\3\\427\\0":I
    invoke-virtual {v3}, Lcom/example/localcast/model/TransferItem;->getId()Ljava/lang/String;

    move-result-object v6

    invoke-static {v6, v1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_0

    .line 308
    sget-object v13, Lcom/example/localcast/model/TransferStatus;->FAILED:Lcom/example/localcast/model/TransferStatus;

    .line 307
    nop

    .line 309
    nop

    .line 308
    nop

    .line 307
    nop

    .line 310
    nop

    .line 307
    const/16 v18, 0x19f

    const/16 v19, 0x0

    move-object v6, v4

    .end local v4    # "$this$map\\1":Ljava/lang/Iterable;
    .local v6, "$this$map\\1":Ljava/lang/Iterable;
    const/4 v4, 0x0

    move-object v7, v5

    .end local v5    # "destination\\2":Ljava/util/Collection;
    .local v7, "destination\\2":Ljava/util/Collection;
    const/4 v5, 0x0

    move-object v8, v6

    .end local v6    # "$this$map\\1":Ljava/lang/Iterable;
    .local v8, "$this$map\\1":Ljava/lang/Iterable;
    const/4 v6, 0x0

    move-object v10, v7

    move-object v9, v8

    .end local v7    # "destination\\2":Ljava/util/Collection;
    .end local v8    # "$this$map\\1":Ljava/lang/Iterable;
    .local v9, "$this$map\\1":Ljava/lang/Iterable;
    .local v10, "destination\\2":Ljava/util/Collection;
    const-wide/16 v7, 0x0

    move-object v11, v9

    move-object v12, v10

    .end local v9    # "$this$map\\1":Ljava/lang/Iterable;
    .end local v10    # "destination\\2":Ljava/util/Collection;
    .local v11, "$this$map\\1":Ljava/lang/Iterable;
    .local v12, "destination\\2":Ljava/util/Collection;
    const-wide/16 v9, 0x0

    move-object v14, v11

    move-object v15, v12

    .end local v11    # "$this$map\\1":Ljava/lang/Iterable;
    .end local v12    # "destination\\2":Ljava/util/Collection;
    .local v14, "$this$map\\1":Ljava/lang/Iterable;
    .local v15, "destination\\2":Ljava/util/Collection;
    const-wide/16 v11, 0x0

    move-object/from16 v16, v14

    .end local v14    # "$this$map\\1":Ljava/lang/Iterable;
    .local v16, "$this$map\\1":Ljava/lang/Iterable;
    const/4 v14, 0x0

    move-object/from16 v26, v15

    move-object/from16 v17, v16

    .end local v15    # "destination\\2":Ljava/util/Collection;
    .end local v16    # "$this$map\\1":Ljava/lang/Iterable;
    .local v17, "$this$map\\1":Ljava/lang/Iterable;
    .local v26, "destination\\2":Ljava/util/Collection;
    const-wide/16 v15, 0x0

    move-object/from16 v0, v26

    move-object/from16 v26, v17

    move-object/from16 v17, p2

    .end local v17    # "$this$map\\1":Ljava/lang/Iterable;
    .local v0, "destination\\2":Ljava/util/Collection;
    .local v26, "$this$map\\1":Ljava/lang/Iterable;
    invoke-static/range {v3 .. v19}, Lcom/example/localcast/model/TransferItem;->copy$default(Lcom/example/localcast/model/TransferItem;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJJLcom/example/localcast/model/TransferStatus;ZJLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/TransferItem;

    move-result-object v4

    move-object v3, v4

    goto :goto_1

    .line 312
    .end local v0    # "destination\\2":Ljava/util/Collection;
    .end local v26    # "$this$map\\1":Ljava/lang/Iterable;
    .restart local v4    # "$this$map\\1":Ljava/lang/Iterable;
    .restart local v5    # "destination\\2":Ljava/util/Collection;
    :cond_0
    move-object/from16 v26, v4

    move-object v0, v5

    .line 427
    .end local v3    # "it\\3":Lcom/example/localcast/model/TransferItem;
    .end local v4    # "$this$map\\1":Ljava/lang/Iterable;
    .end local v5    # "destination\\2":Ljava/util/Collection;
    .end local v25    # "$i$a$-map-MediaRepository$failTransfer$1\\3\\427\\0":I
    .restart local v0    # "destination\\2":Ljava/util/Collection;
    .restart local v26    # "$this$map\\1":Ljava/lang/Iterable;
    :goto_1
    invoke-interface {v0, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    move-object/from16 v3, p2

    move-object v5, v0

    move-object/from16 v4, v26

    move-object/from16 v0, p0

    goto :goto_0

    .line 428
    .end local v0    # "destination\\2":Ljava/util/Collection;
    .end local v24    # "item\\2":Ljava/lang/Object;
    .end local v26    # "$this$map\\1":Ljava/lang/Iterable;
    .restart local v4    # "$this$map\\1":Ljava/lang/Iterable;
    .restart local v5    # "destination\\2":Ljava/util/Collection;
    :cond_1
    move-object v0, v5

    .end local v5    # "destination\\2":Ljava/util/Collection;
    .end local v21    # "$this$mapTo\\2":Ljava/lang/Iterable;
    .end local v22    # "$i$f$mapTo\\2\\425":I
    check-cast v0, Ljava/util/List;

    .line 425
    nop

    .line 305
    .end local v4    # "$this$map\\1":Ljava/lang/Iterable;
    .end local v20    # "$i$f$map\\1\\305":I
    invoke-interface {v2, v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 314
    return-void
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

    .line 24
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->authorizedFolders:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getIndexedVideosFlow()Lkotlinx/coroutines/flow/Flow;
    .locals 1
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Lkotlinx/coroutines/flow/Flow<",
            "Ljava/util/List<",
            "Lcom/example/localcast/storage/db/VideoEntity;",
            ">;>;"
        }
    .end annotation

    .line 40
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->indexedVideosFlow:Lkotlinx/coroutines/flow/Flow;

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

    .line 27
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->mediaItems:Lkotlinx/coroutines/flow/StateFlow;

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

    .line 30
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->transfers:Lkotlinx/coroutines/flow/StateFlow;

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

    .line 33
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->tvDownloads:Lkotlinx/coroutines/flow/StateFlow;

    return-object v0
.end method

.method public final getVideoScanner()Lcom/example/localcast/storage/VideoFileScannerService;
    .locals 1

    .line 39
    iget-object v0, p0, Lcom/example/localcast/storage/MediaRepository;->videoScanner:Lcom/example/localcast/storage/VideoFileScannerService;

    return-object v0
.end method

.method public final loadTvDownloadedFiles()Ljava/util/List;
    .locals 6
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "()",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;"
        }
    .end annotation

    .line 346
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    check-cast v0, Ljava/util/List;

    .line 349
    .local v0, "list":Ljava/util/List;
    iget-object v1, p0, Lcom/example/localcast/storage/MediaRepository;->context:Landroid/content/Context;

    sget-object v2, Landroid/os/Environment;->DIRECTORY_MOVIES:Ljava/lang/String;

    invoke-virtual {v1, v2}, Landroid/content/Context;->getExternalFilesDir(Ljava/lang/String;)Ljava/io/File;

    move-result-object v1

    const-string v2, "LocalCast"

    if-eqz v1, :cond_1

    .local v1, "moviesDir\\1":Ljava/io/File;
    const/4 v3, 0x0

    .line 350
    .local v3, "$i$a$-let-MediaRepository$loadTvDownloadedFiles$1\\1\\349\\0":I
    invoke-direct {p0, v1, v0}, Lcom/example/localcast/storage/MediaRepository;->scanDirectoryForVideos(Ljava/io/File;Ljava/util/List;)V

    .line 351
    new-instance v4, Ljava/io/File;

    invoke-direct {v4, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 352
    .local v4, "sub\\1":Ljava/io/File;
    invoke-virtual {v4}, Ljava/io/File;->exists()Z

    move-result v5

    if-eqz v5, :cond_0

    invoke-direct {p0, v4, v0}, Lcom/example/localcast/storage/MediaRepository;->scanDirectoryForVideos(Ljava/io/File;Ljava/util/List;)V

    .line 353
    :cond_0
    nop

    .line 349
    .end local v1    # "moviesDir\\1":Ljava/io/File;
    .end local v3    # "$i$a$-let-MediaRepository$loadTvDownloadedFiles$1\\1\\349\\0":I
    .end local v4    # "sub\\1":Ljava/io/File;
    nop

    .line 356
    :cond_1
    new-instance v1, Ljava/io/File;

    iget-object v3, p0, Lcom/example/localcast/storage/MediaRepository;->context:Landroid/content/Context;

    invoke-virtual {v3}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object v3

    const-string v4, "downloads"

    invoke-direct {v1, v3, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 357
    .local v1, "internalDir":Ljava/io/File;
    invoke-direct {p0, v1, v0}, Lcom/example/localcast/storage/MediaRepository;->scanDirectoryForVideos(Ljava/io/File;Ljava/util/List;)V

    .line 360
    nop

    .line 361
    :try_start_0
    new-instance v3, Ljava/io/File;

    sget-object v4, Landroid/os/Environment;->DIRECTORY_MOVIES:Ljava/lang/String;

    invoke-static {v4}, Landroid/os/Environment;->getExternalStoragePublicDirectory(Ljava/lang/String;)Ljava/io/File;

    move-result-object v4

    invoke-direct {v3, v4, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 362
    .local v3, "publicDir":Ljava/io/File;
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    move-result v2

    if-eqz v2, :cond_2

    .line 363
    invoke-direct {p0, v3, v0}, Lcom/example/localcast/storage/MediaRepository;->scanDirectoryForVideos(Ljava/io/File;Ljava/util/List;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .end local v3    # "publicDir":Ljava/io/File;
    goto :goto_0

    .line 365
    :catch_0
    move-exception v2

    .line 367
    :cond_2
    :goto_0
    iget-object v2, p0, Lcom/example/localcast/storage/MediaRepository;->_tvDownloads:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v2, v0}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 368
    return-object v0
.end method

.method public final queryDeviceMediaStore(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;
    .locals 3
    .param p1, "$completion"    # Lkotlin/coroutines/Continuation;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Lkotlin/coroutines/Continuation<",
            "-",
            "Ljava/util/List<",
            "Lcom/example/localcast/model/MediaItem;",
            ">;>;)",
            "Ljava/lang/Object;"
        }
    .end annotation

    .line 42
    invoke-static {}, Lkotlinx/coroutines/Dispatchers;->getIO()Lkotlinx/coroutines/CoroutineDispatcher;

    move-result-object v0

    check-cast v0, Lkotlin/coroutines/CoroutineContext;

    new-instance v1, Lcom/example/localcast/storage/MediaRepository$queryDeviceMediaStore$2;

    const/4 v2, 0x0

    invoke-direct {v1, p0, v2}, Lcom/example/localcast/storage/MediaRepository$queryDeviceMediaStore$2;-><init>(Lcom/example/localcast/storage/MediaRepository;Lkotlin/coroutines/Continuation;)V

    check-cast v1, Lkotlin/jvm/functions/Function2;

    invoke-static {v0, v1, p1}, Lkotlinx/coroutines/BuildersKt;->withContext(Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;

    move-result-object v0

    .line 230
    return-object v0
.end method

.method public final toggleFolderAuthorization(Ljava/lang/String;)V
    .locals 19
    .param p1, "folderId"    # Ljava/lang/String;

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    const-string v2, "folderId"

    invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 256
    iget-object v2, v0, Lcom/example/localcast/storage/MediaRepository;->_authorizedFolders:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v3, v0, Lcom/example/localcast/storage/MediaRepository;->_authorizedFolders:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Iterable;

    .local v3, "$this$map\\1":Ljava/lang/Iterable;
    const/4 v4, 0x0

    .line 410
    .local v4, "$i$f$map\\1\\256":I
    new-instance v5, Ljava/util/ArrayList;

    const/16 v6, 0xa

    invoke-static {v3, v6}, Lkotlin/collections/CollectionsKt;->collectionSizeOrDefault(Ljava/lang/Iterable;I)I

    move-result v6

    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    check-cast v5, Ljava/util/Collection;

    .local v5, "destination\\2":Ljava/util/Collection;
    move-object v6, v3

    .local v6, "$this$mapTo\\2":Ljava/lang/Iterable;
    const/4 v7, 0x0

    .line 411
    .local v7, "$i$f$mapTo\\2\\410":I
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_1

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    .line 412
    .local v9, "item\\2":Ljava/lang/Object;
    move-object v10, v9

    check-cast v10, Lcom/example/localcast/model/MediaFolder;

    .local v10, "it\\3":Lcom/example/localcast/model/MediaFolder;
    const/16 v18, 0x0

    .line 257
    .local v18, "$i$a$-map-MediaRepository$toggleFolderAuthorization$1\\3\\412\\0":I
    invoke-virtual {v10}, Lcom/example/localcast/model/MediaFolder;->getId()Ljava/lang/String;

    move-result-object v11

    invoke-static {v11, v1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_0

    invoke-virtual {v10}, Lcom/example/localcast/model/MediaFolder;->isAuthorized()Z

    move-result v11

    xor-int/lit8 v15, v11, 0x1

    const/16 v16, 0xf

    const/16 v17, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const/4 v14, 0x0

    invoke-static/range {v10 .. v17}, Lcom/example/localcast/model/MediaFolder;->copy$default(Lcom/example/localcast/model/MediaFolder;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZILjava/lang/Object;)Lcom/example/localcast/model/MediaFolder;

    move-result-object v11

    move-object v10, v11

    .line 412
    .end local v10    # "it\\3":Lcom/example/localcast/model/MediaFolder;
    .end local v18    # "$i$a$-map-MediaRepository$toggleFolderAuthorization$1\\3\\412\\0":I
    :cond_0
    invoke-interface {v5, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 413
    .end local v9    # "item\\2":Ljava/lang/Object;
    :cond_1
    nop

    .end local v5    # "destination\\2":Ljava/util/Collection;
    .end local v6    # "$this$mapTo\\2":Ljava/lang/Iterable;
    .end local v7    # "$i$f$mapTo\\2\\410":I
    check-cast v5, Ljava/util/List;

    .line 410
    nop

    .line 256
    .end local v3    # "$this$map\\1":Ljava/lang/Iterable;
    .end local v4    # "$i$f$map\\1\\256":I
    invoke-interface {v2, v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    iget-object v2, v0, Lcom/example/localcast/storage/MediaRepository;->context:Landroid/content/Context;

    invoke-static {v2, v1, v5}, Lcom/example/localcast/util/FolderAccessHelper;->onFolderToggled(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)V

    .line 259
    return-void
.end method

.method public final updateTransferProgress(Ljava/lang/String;JJJ)V
    .locals 28
    .param p1, "id"    # Ljava/lang/String;
    .param p2, "transferred"    # J
    .param p4, "speed"    # J
    .param p6, "total"    # J

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    const-string v2, "id"

    invoke-static {v1, v2}, Lkotlin/jvm/internal/Intrinsics;->checkNotNullParameter(Ljava/lang/Object;Ljava/lang/String;)V

    .line 277
    iget-object v2, v0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    iget-object v3, v0, Lcom/example/localcast/storage/MediaRepository;->_transfers:Lkotlinx/coroutines/flow/MutableStateFlow;

    invoke-interface {v3}, Lkotlinx/coroutines/flow/MutableStateFlow;->getValue()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Ljava/lang/Iterable;

    .local v3, "$this$map\\1":Ljava/lang/Iterable;
    const/4 v4, 0x0

    .line 417
    .local v4, "$i$f$map\\1\\277":I
    new-instance v5, Ljava/util/ArrayList;

    const/16 v6, 0xa

    invoke-static {v3, v6}, Lkotlin/collections/CollectionsKt;->collectionSizeOrDefault(Ljava/lang/Iterable;I)I

    move-result v6

    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    check-cast v5, Ljava/util/Collection;

    .local v5, "destination\\2":Ljava/util/Collection;
    move-object v6, v3

    .local v6, "$this$mapTo\\2":Ljava/lang/Iterable;
    const/4 v7, 0x0

    .line 418
    .local v7, "$i$f$mapTo\\2\\417":I
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    move-result-object v8

    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    move-result v9

    if-eqz v9, :cond_3

    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v9

    .line 419
    .local v9, "item\\2":Ljava/lang/Object;
    move-object v10, v9

    check-cast v10, Lcom/example/localcast/model/TransferItem;

    .local v10, "it\\3":Lcom/example/localcast/model/TransferItem;
    const/16 v27, 0x0

    .line 278
    .local v27, "$i$a$-map-MediaRepository$updateTransferProgress$1\\3\\419\\0":I
    invoke-virtual {v10}, Lcom/example/localcast/model/TransferItem;->getId()Ljava/lang/String;

    move-result-object v11

    invoke-static {v11, v1}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v11

    if-eqz v11, :cond_2

    .line 279
    const-wide/16 v11, 0x0

    cmp-long v13, p6, v11

    if-lez v13, :cond_0

    move-wide/from16 v14, p6

    goto :goto_1

    :cond_0
    invoke-virtual {v10}, Lcom/example/localcast/model/TransferItem;->getTotalBytes()J

    move-result-wide v13

    move-wide v14, v13

    .line 280
    .local v14, "newTotal\\3":J
    :goto_1
    nop

    .line 281
    nop

    .line 282
    nop

    .line 283
    nop

    .line 284
    cmp-long v11, v14, v11

    if-lez v11, :cond_1

    cmp-long v11, p2, v14

    if-ltz v11, :cond_1

    sget-object v11, Lcom/example/localcast/model/TransferStatus;->COMPLETED:Lcom/example/localcast/model/TransferStatus;

    goto :goto_2

    :cond_1
    sget-object v11, Lcom/example/localcast/model/TransferStatus;->ACTIVE:Lcom/example/localcast/model/TransferStatus;

    :goto_2
    move-object/from16 v20, v11

    .line 280
    const/16 v25, 0x387

    const/16 v26, 0x0

    const/4 v11, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const/16 v21, 0x0

    const-wide/16 v22, 0x0

    const/16 v24, 0x0

    move-wide/from16 v16, p2

    move-wide/from16 v18, p4

    invoke-static/range {v10 .. v26}, Lcom/example/localcast/model/TransferItem;->copy$default(Lcom/example/localcast/model/TransferItem;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJJLcom/example/localcast/model/TransferStatus;ZJLjava/lang/String;ILjava/lang/Object;)Lcom/example/localcast/model/TransferItem;

    move-result-object v11

    move-object v10, v11

    .end local v14    # "newTotal\\3":J
    goto :goto_3

    .line 286
    :cond_2
    nop

    .line 419
    .end local v10    # "it\\3":Lcom/example/localcast/model/TransferItem;
    .end local v27    # "$i$a$-map-MediaRepository$updateTransferProgress$1\\3\\419\\0":I
    :goto_3
    invoke-interface {v5, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 420
    .end local v9    # "item\\2":Ljava/lang/Object;
    :cond_3
    nop

    .end local v5    # "destination\\2":Ljava/util/Collection;
    .end local v6    # "$this$mapTo\\2":Ljava/lang/Iterable;
    .end local v7    # "$i$f$mapTo\\2\\417":I
    check-cast v5, Ljava/util/List;

    .line 417
    nop

    .line 277
    .end local v3    # "$this$map\\1":Ljava/lang/Iterable;
    .end local v4    # "$i$f$map\\1\\277":I
    invoke-interface {v2, v5}, Lkotlinx/coroutines/flow/MutableStateFlow;->setValue(Ljava/lang/Object;)V

    .line 288
    return-void
.end method
