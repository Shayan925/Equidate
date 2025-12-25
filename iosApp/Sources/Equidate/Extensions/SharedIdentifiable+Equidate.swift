//
//  SharedIdentifiable+Equidate.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-10-07.
//

import Foundation
import Shared

// Conform Shared module classes to Identifiable for SwiftUI sugar

extension Shared.Stock: @retroactive Identifiable {}
extension Shared.Event: @retroactive Identifiable {}
extension Shared.StockSearchResult: @retroactive Identifiable {}
