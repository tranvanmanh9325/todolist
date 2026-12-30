// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "TodoKit",
    platforms: [.iOS(.v18), .macOS(.v15)],
    products: [.library(name: "TodoKit", targets: ["TodoKit"])],
    targets: [
        .target(name: "TodoKit"),
        .testTarget(name: "TodoKitTests", dependencies: ["TodoKit"]),
    ]
)
