import ProjectDescription

let project = Project(
    name: "Equidate",
    settings: .settings(configurations: [
        .debug(name: "Debug", xcconfig: "./xcconfigs/Equidate-Project.xcconfig"), 
        .release(name: "Release", xcconfig: "./xcconfigs/Equidate-Project.xcconfig"), 
    ]),
    targets: [
        .target( 
            name: "Equidate", 
            destinations: .iOS, 
            product: .app,
            bundleId: "dev.tuist.equidate", 
            infoPlist: .extendingDefault(with: [
                "UILaunchStoryboardName": .string("LaunchScreen"),
                "UIRequiredDeviceCapabilities": .array([]),
            ]),
            sources: [
                .glob("Sources/Equidate/**", excluding: ["Sources/Equidate/Storyboards/**"]),
            ], 
            resources: [
                "Resources/**",
                "Sources/Equidate/Storyboards/**",
            ],
            dependencies: [ 
                .framework(path: "Frameworks/Shared.framework"),
                .external(name: "Collections"),
                .external(name: "Algorithms"),
                .external(name: "Kingfisher"),
                .external(name: "Pow"),
                .external(name: "Vortex"),
                .external(name: "SwiftUIX"),
            ], 
            settings: .settings(configurations: [ 
                .debug(name: "Debug", xcconfig: "./xcconfigs/Equidate.xcconfig"), 
                .release(name: "Release", xcconfig: "./xcconfigs/Equidate.xcconfig"), 
            ]) 
        ), 
    ]
)
