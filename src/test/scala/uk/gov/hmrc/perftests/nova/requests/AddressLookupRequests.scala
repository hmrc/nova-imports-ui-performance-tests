/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests.nova.requests

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder

object AddressLookupRequests extends BaseRequest {

  private val beginAddressLookup               = addressLookupPath("begin")
  private val findYourAddress                  = addressLookupPath("lookup")
  private val countryPicker                    = addressLookupPath("country-picker")
  private val enterNonUKAddress                = addressLookupPath("international/edit")
  private val addressSelection                 = addressLookupPath("select")
  private val reviewAndConfirmYourAddress      = addressLookupPath("confirm")
  private val reviewAndConfirmYourNonUKAddress = addressLookupPath("international/confirm")

  def navigateToBeginAddressLookup(isUK: Boolean): HttpRequestBuilder = {

    val expectedNextPage = if (isUK) findYourAddress else countryPicker

    http(s"Begin ${if (isUK) "UK" else "Non-UK"} Address Lookup")
      .get(s"$addressLookupBaseUrl$beginAddressLookup")
      .disableFollowRedirect
      .check(status.is(303))
      .check(header("Location").is(expectedNextPage))
  }

  private def addressConfirmationPath(isUK: Boolean): String =
    if (isUK) reviewAndConfirmYourAddress else reviewAndConfirmYourNonUKAddress

  val navigateToFindYourAddress: HttpRequestBuilder =
    http("Navigate to Find Your Address Page")
      .get(s"$addressLookupBaseUrl$findYourAddress")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Find your address").exists)

  val navigateToFindPurchaserAddress: HttpRequestBuilder =
    http("Navigate to Find the purchaser’s address Page")
      .get(s"$addressLookupBaseUrl$findYourAddress")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Find the purchaser’s address").exists)

  val submitFindYourAddress: HttpRequestBuilder =
    http("Submit Find Your Address Page")
      .post(s"$addressLookupBaseUrl$findYourAddress")
      .formParam("csrfToken", csrfTokenExpr)
      .formParam("postcode", "#{postcode}")
      .formParam("filter", "#{addressFilter}")
      .formParam("continue", "")
      .check(status.is(303))
      .check(
        header("Location")
          .transform(_.takeWhile(_ != '?'))
          .is(addressSelection)
      )
      .check(header("Location").saveAs("addressSelectionPath"))

  val navigateToAddressSelection: HttpRequestBuilder =
    http("Navigate to Address Selection")
      .get(s"$addressLookupBaseUrl#{addressSelectionPath}")
      .check(status.is(303))
      .check(header("Location").is(reviewAndConfirmYourAddress))

  def navigateToReviewAndConfirmAddress(isUK: Boolean): HttpRequestBuilder =
    http(s"Navigate to Review and confirm ${if (isUK) "UK" else "Non-UK"} address Page")
      .get(s"$addressLookupBaseUrl${addressConfirmationPath(isUK)}")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Review and confirm your address").exists)

  def navigateToReviewAndConfirmPurchaserAddress(isUK: Boolean): HttpRequestBuilder =
    http(s"Navigate to Review and confirm purchaser’s ${if (isUK) "UK" else "Non-UK"} address Page")
      .get(s"$addressLookupBaseUrl${addressConfirmationPath(isUK)}")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Review and confirm the purchaser’s address").exists)

  def submitReviewAndConfirmYourAddress(callbackPath: String, isUK: Boolean): HttpRequestBuilder =
    http(s"Submit Review and confirm ${if (isUK) "UK" else "Non-UK"} address Page")
      .post(s"$addressLookupBaseUrl${addressConfirmationPath(isUK)}")
      .formParam("csrfToken", csrfTokenExpr)
      .formParam("continue", "")
      .check(status.is(303))
      .check(header("Location").is(s"$baseUrl$callbackPath?id=#{addressLookupJourneyId}"))

  val navigateToCountryPicker: HttpRequestBuilder =
    http("Navigate to Country Picker Page")
      .get(s"$addressLookupBaseUrl$countryPicker")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Enter the country or territory of your address").exists)

  val submitCountryPicker: HttpRequestBuilder =
    http("Submit Country Picker Page")
      .post(s"$addressLookupBaseUrl$countryPicker")
      .formParam("csrfToken", csrfTokenExpr)
      .formParam("countryCode", "#{nonUKCountryCode}-#{nonUKCountryName}")
      .formParam("continue", "")
      .check(status.is(303))
      .check(header("Location").is(enterNonUKAddress))

  val navigateToEnterNonUKAddress: HttpRequestBuilder =
    http("Navigate to Enter your address Page")
      .get(s"$addressLookupBaseUrl$enterNonUKAddress")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Enter your address").exists)

  val submitNonUKAddress: HttpRequestBuilder =
    http("Submit Enter your address Page")
      .post(s"$addressLookupBaseUrl$enterNonUKAddress")
      .formParam("csrfToken", csrfTokenExpr)
      .formParam("line1", "#{nonUKAddressLine1}")
      .formParam("line2", "#{nonUKAddressLine2}")
      .formParam("line3", "#{nonUKAddressLine3}")
      .formParam("town", "#{nonUKTown}")
      .formParam("postcode", "#{nonUKPostcode}")
      .formParam("countryCode", "#{nonUKCountryCode}")
      .formParam("continue", "")
      .check(status.is(303))
      .check(header("Location").is(reviewAndConfirmYourNonUKAddress))
}
